import { Link } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { motion } from "framer-motion";
import {
  HardHat,
  GitPullRequest,
  AlertTriangle,
  History,
  ArrowRight,
  UploadCloud,
  MessagesSquare,
  CheckCircle2,
  WifiOff,
} from "lucide-react";
import { useAuth } from "../context/AuthContext";
import BlueprintPreview from "../components/ui/BlueprintPreview";
import LanguageSwitcher from "../components/ui/LanguageSwitcher";
import Reveal from "../components/ui/Reveal";

const MODULES = [
  {
    icon: History,
    nom: "PlanVault",
    accroche: "Chaque plan garde sa mémoire",
    description:
      "Déposez vos plans, maquettes BIM et documents techniques. Chaque dépôt devient une version horodatée et signée : plus jamais de \"plan_final_v2_vraiment_final.dwg\".",
  },
  {
    icon: GitPullRequest,
    nom: "ReviewFlow",
    accroche: "Rien ne change sans validation",
    description:
      "Une modification de plan est proposée, commentée par les personnes concernées, puis approuvée ou rejetée avant d'être intégrée à la version officielle.",
  },
  {
    icon: AlertTriangle,
    nom: "SiteTrack",
    accroche: "Le chantier remonte au bureau d'études",
    description:
      "Le chef de chantier signale une anomalie directement sur le plan, elle est assignée, corrigée puis clôturée avec preuve photo — sans coup de fil perdu.",
  },
];

const ETAPES = [
  {
    numero: "01",
    titre: "Déposer",
    description: "Un architecte ou un bureau d'études dépose une nouvelle version d'un plan existant.",
    icon: UploadCloud,
  },
  {
    numero: "02",
    titre: "Discuter",
    description: "Les parties prenantes commentent la révision, zone par zone, avant toute décision.",
    icon: MessagesSquare,
  },
  {
    numero: "03",
    titre: "Valider",
    description: "Le chef de projet approuve ou rejette. Si c'est validé, l'intégration est automatique et tracée.",
    icon: CheckCircle2,
  },
];

const easeOut = [0.22, 1, 0.36, 1];

export default function LandingPage() {
  const { estConnecte } = useAuth();
  const { t } = useTranslation();

  return (
    <div className="bg-paper-100">
      {/* Nav */}
      <header className="border-b border-blueprint-900/10 bg-paper-100/90 backdrop-blur">
        <div className="mx-auto flex max-w-6xl items-center justify-between px-6 py-4">
          <div className="flex items-center gap-2">
            <HardHat className="h-5 w-5 text-blueprint-700" strokeWidth={2.2} />
            <span className="font-display text-lg font-semibold text-blueprint-900">BuildHub</span>
          </div>
          <nav className="flex items-center gap-3">
            {estConnecte ? (
              <Link to="/projets" className="btn-primary transition-transform hover:scale-[1.03] active:scale-95">
                {t("accueil.allerAMesProjets")}
                <ArrowRight className="h-4 w-4" />
              </Link>
            ) : (
              <>
                <Link to="/connexion" className="btn-ghost transition-transform hover:scale-[1.03] active:scale-95">
                  {t("commun.seConnecter")}
                </Link>
                <Link to="/inscription" className="btn-primary transition-transform hover:scale-[1.03] active:scale-95">
                  {t("commun.creerUnCompte")}
                </Link>
              </>
            )}
          </nav>
        </div>
      </header>

      {/* Hero */}
      <section className="overflow-hidden bg-blueprint-900 bg-blueprint-grid bg-grid">
        <div className="mx-auto grid max-w-6xl grid-cols-1 items-center gap-12 px-6 py-20 lg:grid-cols-2 lg:py-28">
          <motion.div
            initial={{ opacity: 0, y: 24 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.65, ease: easeOut }}
          >
            <div className="mb-4 flex items-center gap-3">
              <p className="font-mono text-xs uppercase tracking-widest text-amber-500">
                {t("accueil.tagline")}
              </p>
              <LanguageSwitcher />
            </div>
            <h1 className="mt-4 font-display text-4xl font-semibold leading-tight text-white lg:text-5xl">
              {t("accueil.titre1")}
              <br />
              {t("accueil.titre2")}
            </h1>
            <p className="mt-5 max-w-md text-base text-blueprint-100/80">
              {t("accueil.description")}
            </p>
            <div className="mt-8 flex flex-wrap gap-3">
              <Link
                to="/inscription"
                className="btn-primary transition-transform hover:scale-[1.03] active:scale-95"
              >
                {t("accueil.cta_inscription")}
                <ArrowRight className="h-4 w-4" />
              </Link>
              <a
                href="#fonctionnement"
                className="btn-secondary bg-transparent text-white transition-transform hover:scale-[1.03] hover:bg-white/10 active:scale-95"
              >
                {t("accueil.cta_fonctionnement")}
              </a>
            </div>
          </motion.div>

          <motion.div
            className="flex justify-center lg:justify-end"
            initial={{ opacity: 0, scale: 0.94 }}
            animate={{ opacity: 1, scale: 1 }}
            transition={{ duration: 0.7, delay: 0.15, ease: easeOut }}
          >
            <motion.div
              animate={{ y: [0, -10, 0] }}
              transition={{ duration: 5, repeat: Infinity, ease: "easeInOut" }}
            >
              <BlueprintPreview />
            </motion.div>
          </motion.div>
        </div>
      </section>

      {/* Constat */}
      <section className="mx-auto max-w-6xl px-6 py-16">
        <Reveal className="max-w-2xl">
          <p className="eyebrow">{t("accueil.constat_eyebrow")}</p>
          <h2 className="mt-2 text-2xl font-semibold">
            {t("accueil.constat_titre")}
          </h2>
          <p className="mt-4 text-ink-700">
            {t("accueil.constat_texte")}
          </p>
        </Reveal>
      </section>

      {/* Modules */}
      <section className="border-y border-blueprint-900/10 bg-white py-16">
        <div className="mx-auto max-w-6xl px-6">
          <Reveal>
            <p className="eyebrow">{t("accueil.modules_eyebrow")}</p>
            <h2 className="mt-2 text-2xl font-semibold">{t("accueil.modules_titre")}</h2>
          </Reveal>
          <div className="mt-10 grid grid-cols-1 gap-6 md:grid-cols-3">
            {MODULES.map(({ icon: Icon, nom, accroche, description }, i) => (
              <Reveal key={nom} delay={i * 0.1}>
                <motion.div
                  className="card h-full p-6"
                  whileHover={{ y: -6, boxShadow: "0 12px 24px rgba(15,32,54,0.12)" }}
                  transition={{ duration: 0.25, ease: easeOut }}
                >
                  <div className="mb-4 flex h-10 w-10 items-center justify-center rounded-md bg-blueprint-100">
                    <Icon className="h-5 w-5 text-blueprint-700" />
                  </div>
                  <p className="font-mono text-xs uppercase tracking-widest text-blueprint-500">{nom}</p>
                  <h3 className="mt-1 font-display text-lg font-semibold text-blueprint-900">{accroche}</h3>
                  <p className="mt-2 text-sm text-ink-700">{description}</p>
                </motion.div>
              </Reveal>
            ))}
          </div>
        </div>
      </section>

      {/* Fonctionnement */}
      <section id="fonctionnement" className="mx-auto max-w-6xl px-6 py-16">
        <Reveal>
          <p className="eyebrow">{t("accueil.etapes_eyebrow")}</p>
          <h2 className="mt-2 text-2xl font-semibold">{t("accueil.etapes_titre")}</h2>
        </Reveal>
        <div className="mt-10 grid grid-cols-1 gap-8 md:grid-cols-3">
          {ETAPES.map(({ numero, titre, description, icon: Icon }, i) => (
            <Reveal key={numero} delay={i * 0.12} className="relative">
              <div className="flex items-center gap-3">
                <span className="font-mono text-3xl font-semibold text-blueprint-300">{numero}</span>
                <Icon className="h-5 w-5 text-amber-500" />
              </div>
              <h3 className="mt-3 font-display text-lg font-semibold text-blueprint-900">{titre}</h3>
              <p className="mt-1 text-sm text-ink-700">{description}</p>
              {i < ETAPES.length - 1 && (
                <ArrowRight className="absolute -right-4 top-2 hidden h-4 w-4 text-blueprint-300 md:block" />
              )}
            </Reveal>
          ))}
        </div>
      </section>

      {/* Contexte camerounais */}
      <section className="border-t border-blueprint-900/10 bg-blueprint-900 py-16">
        <Reveal className="mx-auto flex max-w-6xl flex-col items-start gap-6 px-6 md:flex-row md:items-center md:justify-between">
          <div className="max-w-xl">
            <div className="mb-3 flex items-center gap-2 text-amber-500">
              <WifiOff className="h-5 w-5" />
              <p className="font-mono text-xs uppercase tracking-widest">{t("accueil.terrain_eyebrow")}</p>
            </div>
            <h2 className="text-2xl font-semibold text-white">
              {t("accueil.terrain_titre")}
            </h2>
            <p className="mt-3 text-sm text-blueprint-100/80">
              {t("accueil.terrain_texte")}
            </p>
          </div>
          <Link
            to="/inscription"
            className="btn-primary shrink-0 transition-transform hover:scale-[1.03] active:scale-95"
          >
            {t("accueil.cta_inscription")}
            <ArrowRight className="h-4 w-4" />
          </Link>
        </Reveal>
      </section>

      <footer className="px-6 py-8 text-center text-xs text-ink-500">
        <p>{t("accueil.footer")}</p>
      </footer>
    </div>
  );
}
