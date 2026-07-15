import { useEffect, useState } from "react";
import { useParams, Link } from "react-router-dom";
import toast from "react-hot-toast";
import { Check, X, MessageSquare, Info } from "lucide-react";
import * as revisionsApi from "../api/revisions";
import * as commentairesApi from "../api/commentaires";
import * as versionsApi from "../api/versions";
import * as documentsApi from "../api/documents";
import { extractErrorMessage } from "../api/client";
import { PageSpinner } from "../components/ui/Spinner";
import StatusStamp from "../components/ui/StatusStamp";
import Avatar from "../components/ui/Avatar";
import PdfDiffViewer from "../components/ui/PdfDiffViewer";
import BackButton from "../components/ui/BackButton";
import { STATUT_REVISION_LABELS, STATUT_REVISION_COLORS, TYPE_FICHIER_LABELS, formatDate, formatTaille } from "../utils/format";

export default function RevisionDetailPage() {
  const { id } = useParams();
  const [revision, setRevision] = useState(null);
  const [diff, setDiff] = useState(null);
  const [document_, setDocument] = useState(null);
  const [pdfUrls, setPdfUrls] = useState(null);
  const [commentaires, setCommentaires] = useState(null);
  const [nouveauCommentaire, setNouveauCommentaire] = useState("");
  const [envoiCommentaire, setEnvoiCommentaire] = useState(false);
  const [envoiDecision, setEnvoiDecision] = useState(false);

  function charger() {
    revisionsApi.obtenirRevision(id).then((r) => {
      setRevision(r);
      versionsApi
        .comparerVersions(r.versionBaseId, r.versionProposeeId)
        .then((d) => {
          setDiff(d);
          return documentsApi.obtenirDocument(d.base.documentId);
        })
        .then((doc) => {
          setDocument(doc);
          if (doc.typeFichier === "PDF") {
            Promise.all([
              versionsApi.obtenirUrlFichier(r.versionBaseId),
              versionsApi.obtenirUrlFichier(r.versionProposeeId),
            ]).then(([urlBase, urlProposee]) => setPdfUrls({ urlBase, urlProposee }));
          }
        })
        .catch((err) => toast.error(extractErrorMessage(err)));
    }).catch((err) => toast.error(extractErrorMessage(err)));
    commentairesApi.listerCommentaires(id).then(setCommentaires).catch((err) => toast.error(extractErrorMessage(err)));
  }

  useEffect(() => {
    charger();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id]);

  async function handleApprouver() {
    setEnvoiDecision(true);
    try {
      await revisionsApi.approuverRevision(id);
      toast.success("Révision approuvée et fusionnée");
      charger();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    } finally {
      setEnvoiDecision(false);
    }
  }

  async function handleRejeter() {
    const motif = window.prompt("Motif du rejet (optionnel) :") || undefined;
    setEnvoiDecision(true);
    try {
      await revisionsApi.rejeterRevision(id, motif);
      toast.success("Révision rejetée");
      charger();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    } finally {
      setEnvoiDecision(false);
    }
  }

  async function handleCommenter(e) {
    e.preventDefault();
    if (!nouveauCommentaire.trim()) return;
    setEnvoiCommentaire(true);
    try {
      await commentairesApi.ajouterCommentaire({ contenu: nouveauCommentaire, revisionId: id });
      setNouveauCommentaire("");
      commentairesApi.listerCommentaires(id).then(setCommentaires);
    } catch (err) {
      toast.error(extractErrorMessage(err));
    } finally {
      setEnvoiCommentaire(false);
    }
  }

  if (!revision || !commentaires) return <PageSpinner label="Chargement de la révision" />;

  const enAttente = revision.statut === "PROPOSEE" || revision.statut === "EN_REVUE";

  return (
    <div>
      <BackButton to={document_ ? `/documents/${document_.id}` : undefined} label="Retour au document" className="mb-2" />

      <div className="mb-6 flex items-start justify-between">
        <div>
          <div className="mb-2">
            <StatusStamp label={STATUT_REVISION_LABELS[revision.statut]} color={STATUT_REVISION_COLORS[revision.statut]} />
          </div>
          <h1 className="text-2xl font-semibold">{revision.titre}</h1>
          {revision.description && <p className="mt-2 max-w-2xl text-sm text-ink-700">{revision.description}</p>}
          <p className="mt-2 text-xs text-ink-500">
            Proposée par {revision.auteurNomComplet} · {formatDate(revision.dateCreation)}
          </p>
          {revision.validePartNomComplet && (
            <p className="text-xs text-ink-500">
              Décision de {revision.validePartNomComplet} · {formatDate(revision.dateDecision)}
              {revision.motifDecision && <> — « {revision.motifDecision} »</>}
            </p>
          )}
        </div>
        {enAttente && (
          <div className="flex shrink-0 gap-2">
            <button onClick={handleRejeter} disabled={envoiDecision} className="btn-danger">
              <X className="h-4 w-4" />
              Rejeter
            </button>
            <button onClick={handleApprouver} disabled={envoiDecision} className="btn-primary">
              <Check className="h-4 w-4" />
              Approuver et fusionner
            </button>
          </div>
        )}
      </div>

      {diff && (
        <section className="mb-8">
          <h2 className="mb-3 font-display text-base font-semibold text-blueprint-900">Comparaison des versions</h2>

          {document_?.typeFichier === "PDF" ? (
            pdfUrls ? (
              <PdfDiffViewer urlBase={pdfUrls.urlBase} urlProposee={pdfUrls.urlProposee} />
            ) : (
              <PageSpinner label="Chargement des PDF" />
            )
          ) : (
            <>
              <div className="mb-3 flex items-start gap-2 rounded-md border border-blueprint-300 bg-blueprint-100/40 px-3 py-2 text-xs text-blueprint-700">
                <Info className="mt-0.5 h-4 w-4 shrink-0" />
                <p>
                  Le diff visuel intégré n'est disponible que pour les documents PDF. Pour les
                  fichiers {TYPE_FICHIER_LABELS[document_?.typeFichier]}, téléchargez les deux
                  versions pour les comparer dans votre logiciel habituel — l'intégration d'une
                  visionneuse CAO/BIM (ex. via Autodesk Platform Services) est sur la feuille de route.
                </p>
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div className="card p-4">
                  <p className="eyebrow mb-2">Version de base — v{diff.base.numero}</p>
                  <p className="font-mono text-xs text-ink-500">{diff.base.hash.slice(0, 16)}</p>
                  <p className="mt-2 text-sm text-ink-700">{diff.base.commentaire || "Sans commentaire"}</p>
                  <p className="mt-2 text-xs text-ink-500">{formatTaille(diff.base.tailleOctets)} · {diff.base.auteurNomComplet}</p>
                </div>
                <div className="card p-4">
                  <p className="eyebrow mb-2">Version proposée — v{diff.proposee.numero}</p>
                  <p className="font-mono text-xs text-ink-500">{diff.proposee.hash.slice(0, 16)}</p>
                  <p className="mt-2 text-sm text-ink-700">{diff.proposee.commentaire || "Sans commentaire"}</p>
                  <p className="mt-2 text-xs text-ink-500">{formatTaille(diff.proposee.tailleOctets)} · {diff.proposee.auteurNomComplet}</p>
                </div>
              </div>
            </>
          )}
          {diff.identiques && (
            <p className="mt-2 text-xs text-amber-600">Ces deux versions ont un contenu identique (même hash).</p>
          )}
        </section>
      )}

      <section>
        <h2 className="mb-3 flex items-center gap-2 font-display text-base font-semibold text-blueprint-900">
          <MessageSquare className="h-4 w-4" />
          Commentaires ({commentaires.length})
        </h2>

        <div className="mb-4 space-y-3">
          {commentaires.map((c) => (
            <div key={c.id} className="flex gap-3">
              <Avatar nom={c.auteurNomComplet} size="sm" />
              <div className="card flex-1 px-4 py-3">
                <div className="flex items-center justify-between">
                  <p className="text-sm font-medium text-blueprint-900">{c.auteurNomComplet}</p>
                  <p className="text-xs text-ink-500">{formatDate(c.dateCreation)}</p>
                </div>
                <p className="mt-1 text-sm text-ink-700">{c.contenu}</p>
              </div>
            </div>
          ))}
        </div>

        <form onSubmit={handleCommenter} className="flex gap-2">
          <input
            className="input"
            placeholder="Ajouter un commentaire…"
            value={nouveauCommentaire}
            onChange={(e) => setNouveauCommentaire(e.target.value)}
          />
          <button type="submit" disabled={envoiCommentaire} className="btn-secondary shrink-0">
            Commenter
          </button>
        </form>
      </section>
    </div>
  );
}
