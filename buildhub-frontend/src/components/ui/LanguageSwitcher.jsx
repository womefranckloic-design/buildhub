import { useTranslation } from "react-i18next";
import { changerLangue } from "../../i18n";

export default function LanguageSwitcher({ className = "" }) {
  const { i18n } = useTranslation();

  return (
    <div className={`inline-flex overflow-hidden rounded-md border border-white/20 text-xs font-mono ${className}`}>
      {["fr", "en"].map((langue) => (
        <button
          key={langue}
          onClick={() => changerLangue(langue)}
          className={`px-2 py-1 uppercase transition-colors ${
            i18n.language === langue ? "bg-amber-500 text-blueprint-900 font-semibold" : "text-white/70 hover:bg-white/10"
          }`}
        >
          {langue}
        </button>
      ))}
    </div>
  );
}
