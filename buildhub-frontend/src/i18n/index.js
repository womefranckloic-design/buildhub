import i18n from "i18next";
import { initReactI18next } from "react-i18next";
import fr from "./fr";
import en from "./en";

i18n.use(initReactI18next).init({
  resources: {
    fr: { translation: fr },
    en: { translation: en },
  },
  lng: localStorage.getItem("buildhub_langue") || "fr",
  fallbackLng: "fr",
  interpolation: { escapeValue: false },
});

export function changerLangue(langue) {
  i18n.changeLanguage(langue);
  localStorage.setItem("buildhub_langue", langue);
}

export default i18n;
