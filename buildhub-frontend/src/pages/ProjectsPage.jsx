import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { motion } from "framer-motion";
import { Plus, FolderGit2, MapPin } from "lucide-react";
import toast from "react-hot-toast";
import * as projetsApi from "../api/projets";
import { extractErrorMessage } from "../api/client";
import { PageSpinner } from "../components/ui/Spinner";
import EmptyState from "../components/ui/EmptyState";
import Modal from "../components/ui/Modal";
import { STATUT_PROJET_LABELS, formatDateCourt } from "../utils/format";

export default function ProjectsPage() {
  const [projets, setProjets] = useState(null);
  const [modalOuvert, setModalOuvert] = useState(false);
  const [form, setForm] = useState({ nom: "", description: "", localisation: "" });
  const [envoi, setEnvoi] = useState(false);
  const { t } = useTranslation();

  async function charger() {
    try {
      const data = await projetsApi.listerMesProjets();
      setProjets(data);
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  }

  useEffect(() => {
    charger();
  }, []);

  async function handleCreer(e) {
    e.preventDefault();
    setEnvoi(true);
    try {
      await projetsApi.creerProjet(form);
      toast.success("Projet créé");
      setModalOuvert(false);
      setForm({ nom: "", description: "", localisation: "" });
      charger();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    } finally {
      setEnvoi(false);
    }
  }

  if (!projets) return <PageSpinner label="Chargement des projets" />;

  return (
    <div>
      <div className="mb-6 flex items-center justify-between">
        <div>
          <p className="eyebrow">{t("projets.sousTitre")}</p>
          <h1 className="text-2xl font-semibold">{t("projets.titre")}</h1>
        </div>
        <button onClick={() => setModalOuvert(true)} className="btn-primary">
          <Plus className="h-4 w-4" />
          {t("projets.nouveau")}
        </button>
      </div>

      {projets.length === 0 ? (
        <EmptyState
          icon={FolderGit2}
          title={t("projets.aucun")}
          description={t("projets.aucunDescription")}
          action={
            <button onClick={() => setModalOuvert(true)} className="btn-primary">
              <Plus className="h-4 w-4" />
              Créer un projet
            </button>
          }
        />
      ) : (
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
          {projets.map((p, i) => (
            <motion.div
              key={p.id}
              initial={{ opacity: 0, y: 14 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.35, delay: i * 0.05, ease: [0.22, 1, 0.36, 1] }}
              whileHover={{ y: -4, boxShadow: "0 14px 26px rgba(15,32,54,0.14)" }}
            >
              <Link to={`/projets/${p.id}`} className="card flex h-full flex-col gap-3 p-5">
                <div className="flex items-start justify-between">
                  <h3 className="font-display text-lg font-semibold text-blueprint-900">{p.nom}</h3>
                  <span className="rounded-full bg-paper-200 px-2 py-0.5 text-xs font-medium text-ink-700">
                    {STATUT_PROJET_LABELS[p.statut]}
                  </span>
                </div>
                {p.description && <p className="line-clamp-2 text-sm text-ink-500">{p.description}</p>}
                <div className="mt-auto flex items-center justify-between pt-2 text-xs text-ink-500">
                  {p.localisation ? (
                    <span className="flex items-center gap-1">
                      <MapPin className="h-3.5 w-3.5" /> {p.localisation}
                    </span>
                  ) : (
                    <span />
                  )}
                  <span className="font-mono">{formatDateCourt(p.dateCreation)}</span>
                </div>
              </Link>
            </motion.div>
          ))}
        </div>
      )}

      <Modal
        open={modalOuvert}
        onClose={() => setModalOuvert(false)}
        title="Nouveau projet"
        footer={
          <>
            <button className="btn-secondary" onClick={() => setModalOuvert(false)}>
              Annuler
            </button>
            <button className="btn-primary" form="form-nouveau-projet" type="submit" disabled={envoi}>
              Créer le projet
            </button>
          </>
        }
      >
        <form id="form-nouveau-projet" onSubmit={handleCreer} className="space-y-4">
          <div>
            <label className="label">Nom du projet</label>
            <input
              required
              className="input"
              placeholder="Ex. Résidence Les Palmiers"
              value={form.nom}
              onChange={(e) => setForm((f) => ({ ...f, nom: e.target.value }))}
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
            <label className="label">Localisation</label>
            <input
              className="input"
              placeholder="Ex. Yaoundé, Bastos"
              value={form.localisation}
              onChange={(e) => setForm((f) => ({ ...f, localisation: e.target.value }))}
            />
          </div>
        </form>
      </Modal>
    </div>
  );
}
