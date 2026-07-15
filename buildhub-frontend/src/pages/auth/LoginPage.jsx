import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { HardHat, ArrowRight } from "lucide-react";
import toast from "react-hot-toast";
import { useAuth } from "../../context/AuthContext";
import { extractErrorMessage } from "../../api/client";
import LanguageSwitcher from "../../components/ui/LanguageSwitcher";

export default function LoginPage() {
  const { login, chargement } = useAuth();
  const navigate = useNavigate();
  const { t } = useTranslation();
  const [email, setEmail] = useState("");
  const [motDePasse, setMotDePasse] = useState("");

  async function handleSubmit(e) {
    e.preventDefault();
    try {
      await login(email, motDePasse);
      navigate("/projets");
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-blueprint-900 bg-blueprint-grid bg-grid px-4">
      <div className="w-full max-w-sm">
        <div className="mb-4 flex justify-end">
          <LanguageSwitcher />
        </div>
        <div className="mb-8 flex flex-col items-center text-center">
          <div className="mb-3 flex h-12 w-12 items-center justify-center rounded-lg bg-amber-500">
            <HardHat className="h-6 w-6 text-blueprint-900" strokeWidth={2.2} />
          </div>
          <h1 className="font-display text-2xl font-semibold text-white">BuildHub</h1>
          <p className="mt-1 font-mono text-xs uppercase tracking-widest text-blueprint-300">
            {t("auth.collaborationGenieCivil")}
          </p>
        </div>

        <form onSubmit={handleSubmit} className="card space-y-4 p-6">
          <div>
            <label className="label">{t("auth.email")}</label>
            <input
              type="email"
              required
              className="input"
              placeholder="prenom.nom@entreprise.cm"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
            />
          </div>
          <div>
            <label className="label">{t("auth.motDePasse")}</label>
            <input
              type="password"
              required
              className="input"
              placeholder="••••••••"
              value={motDePasse}
              onChange={(e) => setMotDePasse(e.target.value)}
            />
          </div>
          <button type="submit" disabled={chargement} className="btn-primary w-full">
            {t("commun.seConnecter")}
            <ArrowRight className="h-4 w-4" />
          </button>
        </form>

        <p className="mt-5 text-center text-sm text-blueprint-300">
          {t("auth.pasDeCompte")}{" "}
          <Link to="/inscription" className="font-medium text-white underline underline-offset-2">
            {t("commun.creerUnCompte")}
          </Link>
        </p>
      </div>
    </div>
  );
}
