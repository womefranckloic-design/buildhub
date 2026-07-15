# BuildHub — Backend (Spring Boot)

API REST du backend de **BuildHub**, plateforme collaborative de gestion de versions et de
suivi de chantier pour les ingenieurs du Genie Civil ("GitHub pour le BTP").

## Stack technique

- Java 21, Spring Boot 3.3.4 (Web, Data JPA, Security, Validation, Mail, Actuator)
- PostgreSQL
- JWT (jjwt 0.12) pour l'authentification stateless
- Stockage de fichiers : disque local (par defaut) ou S3/MinIO (`buildhub.storage.type=s3`)
- Emails : JavaMailSender (MailHog en developpement)
- Rapports PDF : OpenPDF
- Observabilite : Spring Boot Actuator + Micrometer (Prometheus)
- Lombok, springdoc-openapi (Swagger UI)
- Tests : JUnit 5 + Mockito + AssertJ

## Demarrage rapide

### 1. Lancer les services de developpement (PostgreSQL, MailHog, MinIO)

```bash
docker compose up -d
```

- PostgreSQL : `localhost:5432` (buildhub_db / postgres / postgres)
- MailHog (emails de test) : interface web sur `http://localhost:8025`
- MinIO (S3 de test, optionnel) : console sur `http://localhost:9001` (minioadmin / minioadmin)

### 2. Configurer les variables d'environnement (optionnel, des valeurs par defaut existent)

```bash
export DB_USERNAME=postgres
export DB_PASSWORD=postgres
export JWT_SECRET=$(openssl rand -base64 64 | tr -d '\n')
```

Pour utiliser S3/MinIO au lieu du disque local :
```bash
export STORAGE_TYPE=s3
```

Pour desactiver l'envoi d'emails (utile si MailHog n'est pas lance) :
```bash
export MAIL_ACTIVE=false
```

### 3. Lancer l'application

```bash
./mvnw spring-boot:run
```

L'API est disponible sur `http://localhost:8080`. Documentation Swagger sur
`http://localhost:8080/swagger-ui.html`. Sante et metriques sur `http://localhost:8080/actuator`.

### 4. Lancer les tests

```bash
./mvnw test
```

## Principaux endpoints

| Domaine | Endpoint | Description |
|---|---|---|
| Auth | `POST /api/auth/register` | Creer un compte |
| Auth | `POST /api/auth/login` | Se connecter (retourne un JWT) |
| Utilisateurs | `GET /api/utilisateurs?q=` | Rechercher un utilisateur (nom/prenom/email) |
| Projets | `POST /api/projets` | Creer un projet |
| Projets | `GET /api/projets` | Lister mes projets |
| Projets | `POST /api/projets/{id}/membres` | Ajouter un membre au projet (chef de projet uniquement) |
| Projets | `GET /api/projets/{id}/rapport` | Telecharger le rapport PDF du projet |
| Documents | `POST /api/documents` | Creer un document (plan) dans un projet |
| Documents | `POST /api/documents/{id}/versions` | Deposer une nouvelle version (multipart) |
| Documents | `GET /api/documents/{id}/versions` | Historique des versions |
| Versions | `GET /api/versions/{id}/fichier` | Telecharger le fichier d'une version |
| Versions | `GET /api/versions/comparer?versionBaseId=&versionProposeeId=` | Comparer deux versions |
| Revisions | `POST /api/revisions` | Proposer une revision (pull request) |
| Revisions | `PATCH /api/revisions/{id}/approuver` | Approuver + fusionner (chef de projet / controleur) |
| Revisions | `PATCH /api/revisions/{id}/rejeter` | Rejeter une revision |
| Anomalies | `POST /api/anomalies` | Signaler une anomalie de chantier |
| Anomalies | `PATCH /api/anomalies/{id}/assigner` | Assigner une anomalie (chef de projet uniquement) |
| Anomalies | `PATCH /api/anomalies/{id}/cloturer` | Cloturer une anomalie (chef de projet / chef de chantier) |
| Taches | `POST /api/taches` | Creer une tache |
| Notifications | `GET /api/notifications` | Mes notifications (envoyees aussi par email) |

Toutes les routes, sauf `/api/auth/**`, `/swagger-ui/**` et `/actuator/**`, exigent un header
`Authorization: Bearer <token>` obtenu via `/api/auth/login`.

## Permissions par role de projet

Les actions de gestion (valider/rejeter une revision, assigner/cloturer une anomalie, modifier
ou archiver un projet, ajouter un membre) sont reservees a des roles precis **au sein du
projet concerne** (`MembreProjet.role`), pas au role professionnel global de l'utilisateur :
un Architecte peut tres bien etre Chef de projet sur un chantier et Contributeur simple sur
un autre. Le createur d'un projet garde toujours la main dessus. Voir `ProjectAccessService`.

## Structure du projet

```
src/main/java/com/buildhub/backend/
├── config/         # Securite, JWT, CORS, OpenAPI, proprietes (storage, mail...)
├── controller/     # Controleurs REST
├── dto/            # Objets de transfert (requetes/reponses)
├── entity/         # Entites JPA (Utilisateur, Projet, Document, Version, Revision...)
├── enums/          # Enumerations metier
├── exception/      # Gestion globale des erreurs
├── repository/     # Repositories Spring Data JPA
├── security/       # JWT, UserDetails
└── service/        # Logique metier (dont ProjectAccessService, StorageService, EmailService...)

src/test/java/com/buildhub/backend/
└── service/        # Tests unitaires (machines a etats Revision et Anomalie)
```

## Portee actuelle et prochaines etapes

- **Stockage** : abstraction `StorageService` avec impl. locale et S3/MinIO ; en production,
  prevoir en plus des URLs presignees pour eviter de faire transiter les fichiers par le backend.
- **Rapports PDF** : synthese basique (indicateurs, anomalies ouvertes, dernieres revisions) ;
  pourrait s'enrichir de graphiques et d'un export par periode.
- **Tests** : couverture unitaire des machines a etats (Revision, Anomalie) et des permissions ;
  ajouter des tests d'integration (Testcontainers + PostgreSQL) serait la suite logique.
- **Mode hors-ligne** : le backend accepte deja les requetes de synchronisation differee, la
  logique de file d'attente cote client est implementee au niveau du frontend (PWA).
- **i18n** : les messages d'erreur et notifications sont en francais uniquement pour l'instant.

## Déploiement sur Railway

Le backend est pret pour un deploiement sur [Railway](https://railway.app) : `railway.json`
et `system.properties` (Java 21) sont deja en place, et toute la configuration passe par des
variables d'environnement (aucun fichier a modifier avant de deployer).

### 1. Creer le service et la base de donnees

1. Sur Railway, creer un nouveau projet puis **"Deploy from GitHub repo"** en pointant vers ce
   depot (dossier `buildhub-backend`).
2. Dans le meme projet, ajouter un plugin **PostgreSQL** ("+ New" → "Database" → "PostgreSQL").

### 2. Variables d'environnement du service backend

Railway permet de referencer les variables d'un autre service du meme projet avec la syntaxe
`${{NomDuService.VARIABLE}}`. Dans les variables du service backend :

| Variable | Valeur |
|---|---|
| `DB_HOST` | `${{Postgres.PGHOST}}` |
| `DB_PORT` | `${{Postgres.PGPORT}}` |
| `DB_NAME` | `${{Postgres.PGDATABASE}}` |
| `DB_USERNAME` | `${{Postgres.PGUSER}}` |
| `DB_PASSWORD` | `${{Postgres.PGPASSWORD}}` |
| `JWT_SECRET` | une valeur generee avec `openssl rand -base64 64 \| tr -d '\n'` |
| `CORS_ORIGINS` | l'URL du frontend Vercel une fois deploye (ex. `https://buildhub.vercel.app`) |
| `STORAGE_TYPE` | `s3` (voir note ci-dessous — le disque de Railway n'est pas persistant entre deploiements) |
| `STORAGE_S3_ENDPOINT`, `STORAGE_S3_REGION`, `STORAGE_S3_BUCKET`, `STORAGE_S3_ACCESS_KEY`, `STORAGE_S3_SECRET_KEY` | identifiants d'un bucket S3 (AWS S3, Cloudflare R2, Backblaze B2...) |
| `MAIL_ACTIVE` | `false` tant qu'aucun service SMTP n'est configure, sinon `true` + `MAIL_HOST`/`MAIL_PORT`/`MAIL_USERNAME`/`MAIL_PASSWORD` |

`PORT` est deja fourni automatiquement par Railway et pris en compte (`server.port: ${PORT:8080}`).

> **Stockage des fichiers** : le stockage local (`STORAGE_TYPE=local`, celui utilise par defaut
> en developpement) ecrit sur le disque du conteneur, qui est **recree a chaque deploiement**
> sur Railway — les plans deposes seraient perdus au prochain push. Pour la production, configurer
> `STORAGE_TYPE=s3` avec un vrai bucket S3 (l'implementation est deja prete, voir `S3FileStorageService`).

### 3. Deployer

Railway construit automatiquement l'image via Nixpacks (`mvn -DskipTests clean package` puis
`java -jar target/buildhub-backend.jar`, voir `railway.json`) a chaque push sur la branche
suivie. L'URL publique du service (ex. `https://buildhub-backend-production.up.railway.app`)
sert de base pour `VITE_API_BASE_URL` cote frontend.

Verifier que ça tourne : `https://<votre-service>.up.railway.app/actuator/health` doit
repondre `{"status":"UP"}`.
