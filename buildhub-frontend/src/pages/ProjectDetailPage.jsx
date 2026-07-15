import { useEffect, useState } from "react";
import { useParams, Link } from "react-router-dom";
import toast from "react-hot-toast";
import { FileText, Users, AlertTriangle, ListChecks, Plus, MapPin, FileDown, WifiOff } from "lucide-react";
import * as projetsApi from "../api/projets";
import * as documentsApi from "../api/documents";
import * as anomaliesApi from "../api/anomalies";
import * as tachesApi from "../api/taches";
import { extractErrorMessage } from "../api/client";
import { PageSpinner } from "../components/ui/Spinner";
import EmptyState from "../components/ui/EmptyState";
import Modal from "../components/ui/Modal";
import StatusStamp from "../components/ui/StatusStamp";
import Avatar from "../components/ui/Avatar";
import UserSearchCombobox from "../components/ui/UserSearchCombobox";
import BackButton from "../components/ui/BackButton";
import { listerAnomaliesEnAttente, retirerAnomalieEnAttente, onFileAttenteChange } from "../offline/anomaliesOffline";
import {
  TYPE_FICHIER_LABELS,
  ROLE_LABELS,
  STATUT_ANOMALIE_LABELS,
  STATUT_ANOMALIE_COLORS,
  PRIORITE_LABELS,
  PRIORITE_COLORS,
  STATUT_TACHE_LABELS,
  formatDateCourt,
  formatRelatif,
} from "../utils/format";

const TABS = [
  { key: "documents", label: "Documents", icon: FileText },
  { key: "membres", label: "Membres", icon: Users },
  { key: "anomalies", label: "Anomalies", icon: AlertTriangle },
  { key: "taches", label: "Tâches", icon: ListChecks },
];

export default function ProjectDetailPage() {
  const { id } = useParams();
  const [projet, setProjet] = useState(null);
  const [onglet, setOnglet] = useState("documents");
  const [telechargementRapport, setTelechargementRapport] = useState(false);

  useEffect(() => {
    projetsApi.obtenirProjet(id).then(setProjet).catch((err) => toast.error(extractErrorMessage(err)));
  }, [id]);

  async function handleTelechargerRapport() {
    setTelechargementRapport(true);
    try {
      await projetsApi.telechargerRapport(id, projet.nom);
    } catch (err) {
      toast.error(extractErrorMessage(err));
    } finally {
      setTelechargementRapport(false);
    }
  }

  if (!projet) return <PageSpinner label="Chargement du projet" />;

  return (
    <div>
      <div className="mb-6">
        <BackButton to="/projets" label="Tous les projets" />
        <div className="mt-2 flex items-start justify-between">
          <div>
            <h1 className="text-2xl font-semibold">{projet.nom}</h1>
            {projet.localisation && (
              <p className="mt-1 flex items-center gap-1 text-sm text-ink-500">
                <MapPin className="h-3.5 w-3.5" /> {projet.localisation}
              </p>
            )}
          </div>
          <button onClick={handleTelechargerRapport} disabled={telechargementRapport} className="btn-secondary shrink-0">
            <FileDown className="h-4 w-4" />
            Rapport PDF
          </button>
        </div>
        {projet.description && <p className="mt-3 max-w-2xl text-sm text-ink-700">{projet.description}</p>}
      </div>

      <div className="mb-6 flex gap-1 border-b border-ink-900/10">
        {TABS.map(({ key, label, icon: Icon }) => (
          <button
            key={key}
            onClick={() => setOnglet(key)}
            className={`flex items-center gap-2 border-b-2 px-4 py-2.5 text-sm font-medium transition-colors ${
              onglet === key
                ? "border-blueprint-700 text-blueprint-800"
                : "border-transparent text-ink-500 hover:text-ink-900"
            }`}
          >
            <Icon className="h-4 w-4" />
            {label}
          </button>
        ))}
      </div>

      {onglet === "documents" && <OngletDocuments projetId={id} />}
      {onglet === "membres" && <OngletMembres projetId={id} />}
      {onglet === "anomalies" && <OngletAnomalies projetId={id} />}
      {onglet === "taches" && <OngletTaches projetId={id} membres={null} />}
    </div>
  );
}

// ---------- Documents ----------
function OngletDocuments({ projetId }) {
  const [documents, setDocuments] = useState(null);
  const [modalOuvert, setModalOuvert] = useState(false);
  const [form, setForm] = useState({ nom: "", typeFichier: "DWG" });
  const [envoi, setEnvoi] = useState(false);

  function charger() {
    documentsApi.listerDocuments(projetId).then(setDocuments).catch((err) => toast.error(extractErrorMessage(err)));
  }

  useEffect(() => {
    charger();
  }, [projetId]);

  async function handleCreer(e) {
    e.preventDefault();
    setEnvoi(true);
    try {
      await documentsApi.creerDocument({ ...form, projetId });
      toast.success("Document créé");
      setModalOuvert(false);
      setForm({ nom: "", typeFichier: "DWG" });
      charger();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    } finally {
      setEnvoi(false);
    }
  }

  if (!documents) return <PageSpinner label="Chargement des documents" />;

  return (
    <div>
      <div className="mb-4 flex justify-end">
        <button onClick={() => setModalOuvert(true)} className="btn-secondary">
          <Plus className="h-4 w-4" />
          Nouveau document
        </button>
      </div>

      {documents.length === 0 ? (
        <EmptyState
          icon={FileText}
          title="Aucun document"
          description="Créez un premier document technique (plan, maquette BIM...) pour ce projet."
        />
      ) : (
        <div className="card divide-y divide-ink-900/10">
          {documents.map((d) => (
            <Link
              key={d.id}
              to={`/documents/${d.id}`}
              className="flex items-center justify-between px-5 py-4 hover:bg-paper-100"
            >
              <div>
                <p className="font-medium text-blueprint-900">{d.nom}</p>
                <p className="mt-0.5 text-xs text-ink-500">{TYPE_FICHIER_LABELS[d.typeFichier]}</p>
              </div>
              <div className="text-right text-xs text-ink-500">
                <p className="font-mono">{d.nombreVersions} version(s)</p>
                <p>{formatDateCourt(d.dateCreation)}</p>
              </div>
            </Link>
          ))}
        </div>
      )}

      <Modal
        open={modalOuvert}
        onClose={() => setModalOuvert(false)}
        title="Nouveau document"
        footer={
          <>
            <button className="btn-secondary" onClick={() => setModalOuvert(false)}>
              Annuler
            </button>
            <button className="btn-primary" form="form-nouveau-document" type="submit" disabled={envoi}>
              Créer
            </button>
          </>
        }
      >
        <form id="form-nouveau-document" onSubmit={handleCreer} className="space-y-4">
          <div>
            <label className="label">Nom du document</label>
            <input
              required
              className="input"
              placeholder="Ex. Plan de fondation - Bloc A"
              value={form.nom}
              onChange={(e) => setForm((f) => ({ ...f, nom: e.target.value }))}
            />
          </div>
          <div>
            <label className="label">Type de fichier</label>
            <select
              className="input"
              value={form.typeFichier}
              onChange={(e) => setForm((f) => ({ ...f, typeFichier: e.target.value }))}
            >
              {Object.entries(TYPE_FICHIER_LABELS).map(([k, v]) => (
                <option key={k} value={k}>
                  {v}
                </option>
              ))}
            </select>
          </div>
        </form>
      </Modal>
    </div>
  );
}

// ---------- Membres ----------
function OngletMembres({ projetId }) {
  const [membres, setMembres] = useState(null);
  const [modalOuvert, setModalOuvert] = useState(false);
  const [utilisateurChoisi, setUtilisateurChoisi] = useState(null);
  const [role, setRole] = useState("INGENIEUR_CHEF_PROJET");
  const [envoi, setEnvoi] = useState(false);

  function charger() {
    projetsApi.listerMembres(projetId).then(setMembres).catch((err) => toast.error(extractErrorMessage(err)));
  }

  useEffect(() => {
    charger();
  }, [projetId]);

  function fermerModal() {
    setModalOuvert(false);
    setUtilisateurChoisi(null);
    setRole("INGENIEUR_CHEF_PROJET");
  }

  async function handleAjouter(e) {
    e.preventDefault();
    if (!utilisateurChoisi) {
      toast.error("Sélectionnez un utilisateur dans la liste");
      return;
    }
    setEnvoi(true);
    try {
      await projetsApi.ajouterMembre(projetId, { utilisateurId: utilisateurChoisi.id, role });
      toast.success("Membre ajouté");
      fermerModal();
      charger();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    } finally {
      setEnvoi(false);
    }
  }

  if (!membres) return <PageSpinner label="Chargement des membres" />;

  return (
    <div>
      <div className="mb-4 flex justify-end">
        <button onClick={() => setModalOuvert(true)} className="btn-secondary">
          <Plus className="h-4 w-4" />
          Ajouter un membre
        </button>
      </div>

      <div className="card divide-y divide-ink-900/10">
        {membres.map((m) => (
          <div key={m.id} className="flex items-center gap-3 px-5 py-4">
            <Avatar nom={m.utilisateurNomComplet} />
            <div>
              <p className="font-medium text-blueprint-900">{m.utilisateurNomComplet}</p>
              <p className="text-xs text-ink-500">{ROLE_LABELS[m.role]}</p>
            </div>
          </div>
        ))}
      </div>

      <Modal
        open={modalOuvert}
        onClose={fermerModal}
        title="Ajouter un membre"
        footer={
          <>
            <button className="btn-secondary" onClick={fermerModal}>
              Annuler
            </button>
            <button className="btn-primary" form="form-ajout-membre" type="submit" disabled={envoi}>
              Ajouter
            </button>
          </>
        }
      >
        <form id="form-ajout-membre" onSubmit={handleAjouter} className="space-y-4">
          <div>
            <label className="label">Utilisateur</label>
            <UserSearchCombobox value={utilisateurChoisi} onChange={setUtilisateurChoisi} />
          </div>
          <div>
            <label className="label">Rôle dans le projet</label>
            <select className="input" value={role} onChange={(e) => setRole(e.target.value)}>
              {Object.entries(ROLE_LABELS).map(([k, v]) => (
                <option key={k} value={k}>
                  {v}
                </option>
              ))}
            </select>
          </div>
        </form>
      </Modal>
    </div>
  );
}

// ---------- Anomalies ----------
function OngletAnomalies({ projetId }) {
  const [anomalies, setAnomalies] = useState(null);
  const [modalOuvert, setModalOuvert] = useState(false);
  const [form, setForm] = useState({ titre: "", description: "", priorite: "MOYENNE" });
  const [envoi, setEnvoi] = useState(false);
  const [enAttente, setEnAttente] = useState([]);

  function charger() {
    anomaliesApi.listerAnomalies(projetId).then(setAnomalies).catch((err) => toast.error(extractErrorMessage(err)));
  }

  useEffect(() => {
    charger();
    listerAnomaliesEnAttente().then(setEnAttente);
    const desabonner = onFileAttenteChange((items) => {
      setEnAttente(items);
      // Une synchronisation reussie fait disparaitre l'item de la file : on
      // rafraichit la liste serveur pour l'y voir apparaitre.
      charger();
    });
    return desabonner;
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [projetId]);

  async function handleSignaler(e) {
    e.preventDefault();
    setEnvoi(true);
    const payload = { ...form, projetId };
    try {
      if (!navigator.onLine) {
        throw Object.assign(new Error("hors-ligne"), { code: "OFFLINE" });
      }
      await anomaliesApi.signalerAnomalie(payload);
      toast.success("Anomalie signalée");
      charger();
    } catch (err) {
      const horsLigne = err.code === "OFFLINE" || err.code === "ERR_NETWORK" || !navigator.onLine;
      if (horsLigne) {
        await ajouterAnomalieEnAttente(payload);
        toast("Pas de connexion : l'anomalie sera envoyée automatiquement dès le retour du réseau.", { icon: "📡" });
      } else {
        toast.error(extractErrorMessage(err));
      }
    } finally {
      setEnvoi(false);
      setModalOuvert(false);
      setForm({ titre: "", description: "", priorite: "MOYENNE" });
    }
  }

  async function handleCloturer(id) {
    try {
      await anomaliesApi.cloturerAnomalie(id);
      toast.success("Anomalie clôturée");
      charger();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  }

  if (!anomalies) return <PageSpinner label="Chargement des anomalies" />;

  return (
    <div>
      {enAttente.length > 0 && (
        <div className="mb-4 flex items-center gap-2 rounded-md border border-amber-500/40 bg-amber-100 px-4 py-3 text-sm text-amber-600">
          <WifiOff className="h-4 w-4 shrink-0" />
          <p>
            {enAttente.length} anomalie{enAttente.length > 1 ? "s" : ""} en attente de synchronisation
            (connexion indisponible au moment de l'envoi).
          </p>
        </div>
      )}

      <div className="mb-4 flex justify-end">
        <button onClick={() => setModalOuvert(true)} className="btn-secondary">
          <Plus className="h-4 w-4" />
          Signaler une anomalie
        </button>
      </div>

      {anomalies.length === 0 && enAttente.length === 0 ? (
        <EmptyState
          icon={AlertTriangle}
          title="Aucune anomalie signalée"
          description="Tout va bien sur ce chantier pour le moment."
        />
      ) : (
        <div className="space-y-3">
          {enAttente.map((item) => (
            <div key={item.idLocal} className="card border-dashed border-amber-500/50 p-4 opacity-80">
              <div className="mb-1.5 flex items-center gap-2">
                <StatusStamp label="En attente de réseau" color="amber" />
                <StatusStamp label={PRIORITE_LABELS[item.payload.priorite]} color={PRIORITE_COLORS[item.payload.priorite]} />
              </div>
              <p className="font-medium text-blueprint-900">{item.payload.titre}</p>
              {item.payload.description && <p className="mt-1 text-sm text-ink-500">{item.payload.description}</p>}
            </div>
          ))}
          {anomalies.map((a) => (
            <div key={a.id} className="card p-4">
              <div className="flex items-start justify-between gap-4">
                <div>
                  <div className="mb-1.5 flex items-center gap-2">
                    <StatusStamp label={STATUT_ANOMALIE_LABELS[a.statut]} color={STATUT_ANOMALIE_COLORS[a.statut]} />
                    <StatusStamp label={PRIORITE_LABELS[a.priorite]} color={PRIORITE_COLORS[a.priorite]} />
                  </div>
                  <p className="font-medium text-blueprint-900">{a.titre}</p>
                  {a.description && <p className="mt-1 text-sm text-ink-500">{a.description}</p>}
                  <p className="mt-2 text-xs text-ink-500">
                    Signalée par {a.signaleParNomComplet} · {formatRelatif(a.dateSignalement)}
                    {a.assigneANomComplet && <> · Assignée à {a.assigneANomComplet}</>}
                  </p>
                </div>
                {a.statut !== "CLOTUREE" && (
                  <button onClick={() => handleCloturer(a.id)} className="btn-secondary shrink-0">
                    Clôturer
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}

      <Modal
        open={modalOuvert}
        onClose={() => setModalOuvert(false)}
        title="Signaler une anomalie"
        footer={
          <>
            <button className="btn-secondary" onClick={() => setModalOuvert(false)}>
              Annuler
            </button>
            <button className="btn-danger" form="form-anomalie" type="submit" disabled={envoi}>
              Signaler
            </button>
          </>
        }
      >
        <form id="form-anomalie" onSubmit={handleSignaler} className="space-y-4">
          <div>
            <label className="label">Titre</label>
            <input
              required
              className="input"
              placeholder="Ex. Fissure sur poteau B3"
              value={form.titre}
              onChange={(e) => setForm((f) => ({ ...f, titre: e.target.value }))}
            />
          </div>
          <div>
            <label className="label">Description</label>
            <textarea
              className="input"
              rows={3}
              value={form.description}
              onChange={(e) => setForm((f) => ({ ...f, description: e.target.value }))}
            />
          </div>
          <div>
            <label className="label">Priorité</label>
            <select
              className="input"
              value={form.priorite}
              onChange={(e) => setForm((f) => ({ ...f, priorite: e.target.value }))}
            >
              {Object.entries(PRIORITE_LABELS).map(([k, v]) => (
                <option key={k} value={k}>
                  {v}
                </option>
              ))}
            </select>
          </div>
        </form>
      </Modal>
    </div>
  );
}

// ---------- Taches ----------
function OngletTaches({ projetId }) {
  const [taches, setTaches] = useState(null);
  const [modalOuvert, setModalOuvert] = useState(false);
  const [form, setForm] = useState({ titre: "", description: "", echeance: "" });
  const [envoi, setEnvoi] = useState(false);

  function charger() {
    tachesApi.listerTaches(projetId).then(setTaches).catch((err) => toast.error(extractErrorMessage(err)));
  }

  useEffect(() => {
    charger();
  }, [projetId]);

  async function handleCreer(e) {
    e.preventDefault();
    setEnvoi(true);
    try {
      await tachesApi.creerTache({ ...form, projetId, echeance: form.echeance || null });
      toast.success("Tâche créée");
      setModalOuvert(false);
      setForm({ titre: "", description: "", echeance: "" });
      charger();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    } finally {
      setEnvoi(false);
    }
  }

  async function handleChangerStatut(id, statut) {
    try {
      await tachesApi.changerStatutTache(id, statut);
      charger();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  }

  if (!taches) return <PageSpinner label="Chargement des tâches" />;

  return (
    <div>
      <div className="mb-4 flex justify-end">
        <button onClick={() => setModalOuvert(true)} className="btn-secondary">
          <Plus className="h-4 w-4" />
          Nouvelle tâche
        </button>
      </div>

      {taches.length === 0 ? (
        <EmptyState icon={ListChecks} title="Aucune tâche" description="Ajoutez une première tâche de suivi." />
      ) : (
        <div className="card divide-y divide-ink-900/10">
          {taches.map((t) => (
            <div key={t.id} className="flex items-center justify-between px-5 py-4">
              <div>
                <p className="font-medium text-blueprint-900">{t.titre}</p>
                {t.echeance && <p className="text-xs text-ink-500">Échéance : {formatDateCourt(t.echeance)}</p>}
              </div>
              <select
                className="input w-auto py-1 text-xs"
                value={t.statut}
                onChange={(e) => handleChangerStatut(t.id, e.target.value)}
              >
                {Object.entries(STATUT_TACHE_LABELS).map(([k, v]) => (
                  <option key={k} value={k}>
                    {v}
                  </option>
                ))}
              </select>
            </div>
          ))}
        </div>
      )}

      <Modal
        open={modalOuvert}
        onClose={() => setModalOuvert(false)}
        title="Nouvelle tâche"
        footer={
          <>
            <button className="btn-secondary" onClick={() => setModalOuvert(false)}>
              Annuler
            </button>
            <button className="btn-primary" form="form-nouvelle-tache" type="submit" disabled={envoi}>
              Créer
            </button>
          </>
        }
      >
        <form id="form-nouvelle-tache" onSubmit={handleCreer} className="space-y-4">
          <div>
            <label className="label">Titre</label>
            <input
              required
              className="input"
              value={form.titre}
              onChange={(e) => setForm((f) => ({ ...f, titre: e.target.value }))}
            />
          </div>
          <div>
            <label className="label">Description</label>
            <textarea
              className="input"
              rows={3}
              value={form.description}
              onChange={(e) => setForm((f) => ({ ...f, description: e.target.value }))}
            />
          </div>
          <div>
            <label className="label">Échéance</label>
            <input
              type="date"
              className="input"
              value={form.echeance}
              onChange={(e) => setForm((f) => ({ ...f, echeance: e.target.value }))}
            />
          </div>
        </form>
      </Modal>
    </div>
  );
}
