import { useEffect, useState } from "react";
import { useParams, Link } from "react-router-dom";
import toast from "react-hot-toast";
import { Upload, GitPullRequest, Plus, FileStack } from "lucide-react";
import * as documentsApi from "../api/documents";
import * as revisionsApi from "../api/revisions";
import { extractErrorMessage } from "../api/client";
import { PageSpinner } from "../components/ui/Spinner";
import EmptyState from "../components/ui/EmptyState";
import Modal from "../components/ui/Modal";
import StatusStamp from "../components/ui/StatusStamp";
import BackButton from "../components/ui/BackButton";
import {
  TYPE_FICHIER_LABELS,
  STATUT_REVISION_LABELS,
  STATUT_REVISION_COLORS,
  formatDate,
  formatTaille,
} from "../utils/format";

export default function DocumentDetailPage() {
  const { id } = useParams();
  const [document_, setDocument] = useState(null);
  const [versions, setVersions] = useState(null);
  const [revisions, setRevisions] = useState(null);

  const [modalUpload, setModalUpload] = useState(false);
  const [fichier, setFichier] = useState(null);
  const [commentaire, setCommentaire] = useState("");
  const [envoiUpload, setEnvoiUpload] = useState(false);

  const [modalRevision, setModalRevision] = useState(false);
  const [formRevision, setFormRevision] = useState({ titre: "", description: "", versionBaseId: "", versionProposeeId: "" });
  const [envoiRevision, setEnvoiRevision] = useState(false);

  function charger() {
    documentsApi.obtenirDocument(id).then(setDocument).catch((err) => toast.error(extractErrorMessage(err)));
    documentsApi.historiqueVersions(id).then(setVersions).catch((err) => toast.error(extractErrorMessage(err)));
    revisionsApi.listerRevisions(id).then(setRevisions).catch((err) => toast.error(extractErrorMessage(err)));
  }

  useEffect(() => {
    charger();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id]);

  async function handleUpload(e) {
    e.preventDefault();
    if (!fichier) {
      toast.error("Sélectionnez un fichier à déposer");
      return;
    }
    setEnvoiUpload(true);
    try {
      await documentsApi.deposerVersion(id, fichier, commentaire);
      toast.success("Version déposée");
      setModalUpload(false);
      setFichier(null);
      setCommentaire("");
      charger();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    } finally {
      setEnvoiUpload(false);
    }
  }

  async function handleProposerRevision(e) {
    e.preventDefault();
    setEnvoiRevision(true);
    try {
      await revisionsApi.proposerRevision(formRevision);
      toast.success("Révision proposée");
      setModalRevision(false);
      setFormRevision({ titre: "", description: "", versionBaseId: "", versionProposeeId: "" });
      charger();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    } finally {
      setEnvoiRevision(false);
    }
  }

  if (!document_ || !versions || !revisions) return <PageSpinner label="Chargement du document" />;

  return (
    <div>
      <BackButton to={`/projets/${document_.projetId}`} label="Retour au projet" />

      <div className="mt-2 mb-6 flex items-start justify-between">
        <div>
          <h1 className="text-2xl font-semibold">{document_.nom}</h1>
          <p className="mt-1 text-sm text-ink-500">{TYPE_FICHIER_LABELS[document_.typeFichier]}</p>
        </div>
        <div className="flex gap-2">
          <button className="btn-secondary" onClick={() => setModalRevision(true)}>
            <GitPullRequest className="h-4 w-4" />
            Proposer une révision
          </button>
          <button className="btn-primary" onClick={() => setModalUpload(true)}>
            <Upload className="h-4 w-4" />
            Déposer une version
          </button>
        </div>
      </div>

      <section className="mb-8">
        <h2 className="mb-3 font-display text-base font-semibold text-blueprint-900">Historique des versions</h2>
        {versions.length === 0 ? (
          <EmptyState icon={FileStack} title="Aucune version déposée" description="Déposez le premier fichier de ce document." />
        ) : (
          <div className="card divide-y divide-ink-900/10">
            {versions.map((v) => (
              <div key={v.id} className="flex items-center justify-between px-5 py-3.5">
                <div className="flex items-center gap-3">
                  <span className="font-mono text-sm font-semibold text-blueprint-700">v{v.numero}</span>
                  <div>
                    <p className="text-sm text-ink-900">{v.commentaire || <span className="text-ink-500">Sans commentaire</span>}</p>
                    <p className="font-mono text-xs text-ink-500">{v.hash.slice(0, 12)} · {formatTaille(v.tailleOctets)}</p>
                  </div>
                </div>
                <div className="text-right text-xs text-ink-500">
                  <p>{v.auteurNomComplet}</p>
                  <p>{formatDate(v.dateDepot)}</p>
                </div>
              </div>
            ))}
          </div>
        )}
      </section>

      <section>
        <h2 className="mb-3 font-display text-base font-semibold text-blueprint-900">Révisions proposées</h2>
        {revisions.length === 0 ? (
          <EmptyState
            icon={GitPullRequest}
            title="Aucune révision proposée"
            description="Proposez une révision entre deux versions pour lancer un cycle de validation."
          />
        ) : (
          <div className="space-y-3">
            {revisions.map((r) => (
              <Link key={r.id} to={`/revisions/${r.id}`} className="card block p-4 hover:shadow-lg">
                <div className="flex items-start justify-between">
                  <div>
                    <div className="mb-1.5">
                      <StatusStamp label={STATUT_REVISION_LABELS[r.statut]} color={STATUT_REVISION_COLORS[r.statut]} />
                    </div>
                    <p className="font-medium text-blueprint-900">{r.titre}</p>
                    <p className="mt-1 font-mono text-xs text-ink-500">
                      v{r.versionBaseNumero} → v{r.versionProposeeNumero}
                    </p>
                  </div>
                  <div className="text-right text-xs text-ink-500">
                    <p>{r.auteurNomComplet}</p>
                    <p>{formatDate(r.dateCreation)}</p>
                  </div>
                </div>
              </Link>
            ))}
          </div>
        )}
      </section>

      <Modal
        open={modalUpload}
        onClose={() => setModalUpload(false)}
        title="Déposer une nouvelle version"
        footer={
          <>
            <button className="btn-secondary" onClick={() => setModalUpload(false)}>
              Annuler
            </button>
            <button className="btn-primary" form="form-upload" type="submit" disabled={envoiUpload}>
              Déposer
            </button>
          </>
        }
      >
        <form id="form-upload" onSubmit={handleUpload} className="space-y-4">
          <div>
            <label className="label">Fichier</label>
            <input
              type="file"
              required
              className="input"
              onChange={(e) => setFichier(e.target.files?.[0] || null)}
            />
          </div>
          <div>
            <label className="label">Commentaire</label>
            <textarea
              className="input"
              rows={2}
              placeholder="Ex. Mise à jour suite aux observations du bureau de contrôle"
              value={commentaire}
              onChange={(e) => setCommentaire(e.target.value)}
            />
          </div>
        </form>
      </Modal>

      <Modal
        open={modalRevision}
        onClose={() => setModalRevision(false)}
        title="Proposer une révision"
        footer={
          <>
            <button className="btn-secondary" onClick={() => setModalRevision(false)}>
              Annuler
            </button>
            <button className="btn-primary" form="form-revision" type="submit" disabled={envoiRevision}>
              Proposer
            </button>
          </>
        }
      >
        <form id="form-revision" onSubmit={handleProposerRevision} className="space-y-4">
          <div>
            <label className="label">Titre</label>
            <input
              required
              className="input"
              placeholder="Ex. Correction des cotes du plan de fondation"
              value={formRevision.titre}
              onChange={(e) => setFormRevision((f) => ({ ...f, titre: e.target.value }))}
            />
          </div>
          <div>
            <label className="label">Description</label>
            <textarea
              className="input"
              rows={2}
              value={formRevision.description}
              onChange={(e) => setFormRevision((f) => ({ ...f, description: e.target.value }))}
            />
          </div>
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="label">Version de base</label>
              <select
                required
                className="input"
                value={formRevision.versionBaseId}
                onChange={(e) => setFormRevision((f) => ({ ...f, versionBaseId: e.target.value }))}
              >
                <option value="">Choisir…</option>
                {versions.map((v) => (
                  <option key={v.id} value={v.id}>
                    v{v.numero}
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label className="label">Version proposée</label>
              <select
                required
                className="input"
                value={formRevision.versionProposeeId}
                onChange={(e) => setFormRevision((f) => ({ ...f, versionProposeeId: e.target.value }))}
              >
                <option value="">Choisir…</option>
                {versions.map((v) => (
                  <option key={v.id} value={v.id}>
                    v{v.numero}
                  </option>
                ))}
              </select>
            </div>
          </div>
          {versions.length < 2 && (
            <p className="text-xs text-amber-600">
              Il faut au moins deux versions déposées pour proposer une révision.
            </p>
          )}
        </form>
      </Modal>
    </div>
  );
}
