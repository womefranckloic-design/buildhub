import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";
import { VitePWA } from "vite-plugin-pwa";

export default defineConfig({
  plugins: [
    react(),
    VitePWA({
      registerType: "autoUpdate",
      // Precache minimal : seule la coquille de l'application est mise en
      // cache. Les donnees (projets, documents...) restent en ligne ; seul
      // le signalement d'anomalies fonctionne hors-ligne, via la file
      // d'attente IndexedDB (voir src/offline/anomaliesOffline.js).
      workbox: {
        globPatterns: ["**/*.{js,css,html,svg,png,ico}"],
      },
      manifest: {
        name: "BuildHub — Collaboration Génie Civil",
        short_name: "BuildHub",
        description:
          "Plateforme collaborative de gestion de versions et de suivi de chantier pour les ingénieurs du Génie Civil.",
        theme_color: "#14283D",
        background_color: "#14283D",
        display: "standalone",
        start_url: "/",
        icons: [
          { src: "/icons/icon-192.png", sizes: "192x192", type: "image/png" },
          { src: "/icons/icon-512.png", sizes: "512x512", type: "image/png" },
        ],
      },
    }),
  ],
  server: {
    port: 5173,
    proxy: {
      "/api": {
        target: "http://localhost:8080",
        changeOrigin: true,
      },
      "/uploads": {
        target: "http://localhost:8080",
        changeOrigin: true,
      },
    },
  },
});
