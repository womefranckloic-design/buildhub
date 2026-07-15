import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { HardHat, ArrowRight } from "lucide-react";
import toast from "react-hot-toast";
import { useAuth } from "../../context/AuthContext";
import { extractErrorMessage } from "../../api/client";
import { ROLE_LABELS } from "../../utils/format";
import LanguageSwitcher from "../../components/ui/LanguageSwitcher";

const ROLES_INSCRIPTIBLES = [
  "ARCHITECTE",
  "INGENIEUR_CHEF_PROJET",
  "CHEF_CHANTIER",
  "CONTROLEUR_TECHNIQUE",
  "MAITRE_OUVRAGE",
  "SOUS_TRAITANT",
];

export default function RegisterPage() {
  const { register, chargement } = useAuth();
  const navigate = useNavigate();
  const { t } = useTranslation();
  const [form, setForm] = useState({
    nom: "",
    prenom: "",
    email: "",
    motDePasse: "",
    telephone: "",
    role: "INGENIEUR_CHEF_PROJET",
  });

  function update(field, value) {
    setForm((f) => ({ ...f, [field]: value }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    try {
      await register(form);
      toast.success("Compte créé avec succès");
      navigate("/projets");
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-blueprint-900 bg-blueprint-grid bg-grid px-4 py-10">
      <div className="w-full max-w-md">
        <div className="mb-4 flex justify-end">
          <LanguageSwitcher />
        </div>
        <div className="mb-6 flex flex-col items-center text-center">
          <div className="mb-3 flex h-12 w-12 items-center justify-center rounded-lg bg-amber-500">
            <HardHat className="h-6 w-6 text-blueprint-900" strokeWidth={2.2} />
          </div>
          <h1 className="font-display text-2xl font-semibold text-white">{t("commun.creerUnCompte")}</h1>
          <p className="mt-1 font-mono text-xs uppercase tracking-widest text-blueprint-300">
            {t("auth.rejoindreBuildHub")}
          </p>
        </div>

        <form onSubmit={handleSubmit} className="card space-y-4 p-6">
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="label">{t("auth.prenom")}</label>
              <input required className="input" value={form.prenom} onChange={(e) => update("prenom", e.target.value)} />
            </div>
            <div>
              <label className="label">{t("auth.nom")}</label>
              <input required className="input" value={form.nom} onChange={(e) => update("nom", e.target.value)} />
            </div>
          </div>

          <div>
            <label className="label">{t("auth.email")}</label>
            <input
              type="email"
              required
              className="input"
              value={form.email}
              onChange={(e) => update("email", e.target.value)}
            />
          </div>

          <div>
            <label className="label">{t("auth.telephone")}</label>
            <input className="input" value={form.telephone} onChange={(e) => update("telephone", e.target.value)} />
          </div>

          <div>
            <label className="label">{t("auth.motDePasse")}</label>
            <input
              type="password"
              required
              minLength={8}
              className="input"
              placeholder="8 caractères minimum"
              value={form.motDePasse}
              onChange={(e) => update("motDePasse", e.target.value)}
            />
          </div>

          <div>
            <label className="label">{t("auth.votreRole")}</label>
            <select className="input" value={form.role} onChange={(e) => update("role", e.target.value)}>
              {ROLES_INSCRIPTIBLES.map((r) => (
                <option key={r} value={r}>
                  {ROLE_LABELS[r]}
                </option>
              ))}
            </select>
          </div>

          <button type="submit" disabled={chargement} className="btn-primary w-full">
            {t("auth.creerMonCompte")}
            <ArrowRight className="h-4 w-4" />
          </button>
        </form>

        <p className="mt-5 text-center text-sm text-blueprint-300">
          {t("auth.dejaInscrit")}{" "}
          <Link to="/connexion" className="font-medium text-white underline underline-offset-2">
            {t("commun.seConnecter")}
          </Link>
        </p>
      </div>
    </div>
  );
}
