# BuildHub — Frontend (React + Vite + Tailwind)

Interface web de **BuildHub**, plateforme collaborative de gestion de versions et de suivi
de chantier pour les ingenieurs du Genie Civil. Consomme l'API REST du backend Spring Boot.

## Stack technique

- React 18 + Vite 5, React Router 6
- Tailwind CSS (palette et typographie personnalisees — voir `tailwind.config.js`)
- Axios (client HTTP + intercepteur JWT)
- react-i18next (interface bilingue FR/EN)
- react-pdf / pdf.js (diff visuel des documents PDF)
- idb + vite-plugin-pwa (file d'attente hors-ligne pour le signalement d'anomalies)
- lucide-react (icones), react-hot-toast (notifications), date-fns (dates)

## Demarrage rapide

Le backend Spring Boot doit tourner sur `http://localhost:8080` (voir `buildhub-backend/README.md`).

```bash
npm install
npm run dev
```

L'application est disponible sur `http://localhost:5173`. Le serveur de developpement Vite
redirige automatiquement `/api/**` vers `http://localhost:8080`.

## Build de production

```bash
npm run build
npm run preview
```

## Structure du projet

```
src/
├── api/             # Client Axios + un module par ressource
├── components/
│   ├── layout/       # Sidebar, layout applicatif
│   └── ui/           # StatusStamp, Avatar, Modal, UserSearchCombobox, PdfDiffViewer...
├── context/          # AuthContext (JWT, utilisateur courant)
├── i18n/             # Configuration i18next + ressources fr/en
├── offline/          # File d'attente IndexedDB pour le signalement hors-ligne d'anomalies
├── pages/            # Une page par ecran (+ pages/auth, LandingPage)
└── utils/            # Formatage dates, libelles des enums metier
```

## Fonctionnalites

- **Page d'accueil publique** avant inscription (`/`), avec presentation des 3 modules
- **Authentification** : inscription (choix du role), connexion, session persistee
- **Projets** : creation, liste, detail (onglets Documents / Membres / Anomalies / Taches)
- **PlanVault** : depot de versions, historique
- **ReviewFlow** : proposition de revision, commentaires, approbation/rejet, **diff visuel
  reel pour les PDF** (side-by-side, page par page) ; pour DWG/RVT/IFC, comparaison par
  metadonnees avec une note expliquant la limite actuelle
- **SiteTrack** : signalement d'anomalies (avec **file d'attente hors-ligne** : si le reseau
  est indisponible au moment du signalement, l'anomalie est stockee localement puis envoyee
  automatiquement au retour de connexion), gestion des taches
- **Recherche d'utilisateurs** (nom/prenom/email) pour ajouter un membre a un projet, au lieu
  d'un UUID brut
- **Rapport PDF de projet** telechargeable depuis la page de detail
- **Notifications**, **selecteur de langue FR/EN** (barre laterale, pages publiques)

## Portee actuelle et limites connues

- **i18n** : l'infrastructure (i18next + selecteur) et les pages Accueil, Authentification,
  Notifications, Projets et la navigation sont entierement traduites en FR/EN. Les formulaires
  plus denses (onglets du detail de projet, detail de document/revision) restent en francais
  pour l'instant ; ils suivent le meme pattern (`useTranslation` + cles dans `src/i18n/fr.js`
  et `en.js`) et peuvent etre migres progressivement.
- **Diff visuel** : reellement fonctionnel pour les PDF uniquement. Les formats CAO/BIM
  necessiteraient un moteur de rendu dedie (ex. Autodesk Platform Services).
- **Mode hors-ligne** : couvre le signalement d'anomalies (cas d'usage terrain documente dans
  le rapport de conception), pas l'integralite de l'application.
- **PWA** : manifest et service worker de precache de la coquille applicative sont en place ;
  les icones fournies sont des placeholders a remplacer par un vrai logo avant publication.

## Déploiement sur Vercel

Le frontend est pret pour un deploiement sur [Vercel](https://vercel.com) : `vercel.json` est
deja en place (routage SPA + cache des assets).

### 1. Importer le projet

Sur Vercel, **"Add New" → "Project"**, importer ce depot en pointant vers le dossier
`buildhub-frontend`. Vercel detecte automatiquement Vite (build command `npm run build`,
dossier de sortie `dist` — deja precise dans `vercel.json` par securite).

### 2. Variable d'environnement

Dans **Settings → Environment Variables** du projet Vercel, ajouter (voir
`.env.production.example`) :

| Variable | Valeur |
|---|---|
| `VITE_API_BASE_URL` | URL publique du backend Railway suivie de `/api`, ex. `https://buildhub-backend-production.up.railway.app/api` |

Sans cette variable, le frontend retombe sur `/api` en relatif, ce qui ne fonctionne qu'en
developpement local (grace au proxy Vite) — en production sur Vercel il n'y a pas de backend
a proxifier, l'URL complete est donc obligatoire.

### 3. Deployer, puis boucler sur le backend

Une fois le premier deploiement termine, Vercel attribue une URL (ex.
`https://buildhub.vercel.app`). Retourner sur Railway et mettre a jour la variable
`CORS_ORIGINS` du backend avec cette URL exacte, sinon le navigateur bloquera les requetes
(erreur CORS). Un redeploiement du backend n'est pas necessaire : Railway relance
automatiquement le service quand une variable d'environnement change.

### Notes

- Le manifest PWA et le service worker fonctionnent nativement sur Vercel (HTTPS fourni
  automatiquement).
- Chaque push sur la branche suivie declenche un nouveau deploiement ; les pull requests
  beneficient d'URLs de previsualisation automatiques.
