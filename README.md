# Portfolio : backend

API REST du portfolio : contenu public, tableau de bord d'administration et formulaire de contact.

Spring Boot 4.1 · Java 25 · PostgreSQL 17 · Flyway · Spring Security (JWT) · springdoc

## Démarrer en local

Prérequis : Java 25, Maven (ou `./mvnw`) et un PostgreSQL. Le plus simple pour la base est d'utiliser celle du `compose.yaml` situé à côté des dossiers `backend` et `frontend` :

```bash
docker compose up -d db
```

Puis, depuis ce dossier :

```bash
cp .env.example .env   # puis renseigner les valeurs
./mvnw spring-boot:run
```

Lancez la commande depuis ce dossier : c'est là que `.env` est lu. L'API écoute sur http://localhost:8080.

## Variables d'environnement

| Variable | Rôle | Défaut |
|---|---|---|
| `DB_HOST`, `DB_PORT` | Serveur PostgreSQL | `localhost`, `5432` |
| `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD` | Base et accès | obligatoires |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Compte unique du dashboard (mot de passe de 8 à 72 caractères) | obligatoires |
| `JWT_SECRET` | Clé de signature, 32 caractères minimum (`openssl rand -base64 48`) | obligatoire |
| `JWT_ACCESS_TTL`, `JWT_REFRESH_TTL` | Durées de vie des jetons | `15m`, `7d` |
| `COOKIE_SECURE` | Cookie réservé au HTTPS (accepté sur `http://localhost`) | `true` |
| `SWAGGER_ENABLED` | Documentation Swagger, à désactiver en production | `true` |
| `BREVO_API_KEY` | Clé API Brevo (`xkeysib-…`) | vide : le contact répond `503` |
| `CONTACT_SENDER` | Expéditeur, à vérifier dans Brevo | `ADMIN_EMAIL` |
| `CONTACT_RECIPIENT` | Boîte qui reçoit les messages | `ADMIN_EMAIL` |
| `CONTACT_DAILY_LIMIT` | Messages par jour, tous visiteurs confondus | `50` |
| `SITE_URL` | Adresse publique du site (`https://…`), pour le motif de fond de l'email | vide : fond uni |
| `PORT` | Port HTTP (fourni par Render) | `8080` |

Ne versionnez jamais `.env`. Ne définissez pas `CONTACT_SENDER` ou `CONTACT_RECIPIENT` avec une valeur vide.

## Documentation de l'API

- Swagger UI : http://localhost:8080/swagger-ui.html
- OpenAPI : http://localhost:8080/v3/api-docs

| Route | Accès |
|---|---|
| `GET /api/portfolio`, `GET /api/files/{id}` | public |
| `POST /api/contact` | public, limité |
| `POST /api/auth/login`, `/refresh`, `/logout` | public |
| `GET /api/auth/me` | jeton |
| `/api/admin/**` | jeton |

## Authentification

`login` renvoie un access token, à envoyer dans `Authorization: Bearer …`, et pose un refresh token en cookie HttpOnly. Le refresh token ne sert qu'une fois : sa réutilisation révoque toute la connexion.

## Formulaire de contact

Le message est enregistré dans la table `contact_message`, puis envoyé par l'API HTTPS de Brevo (Render gratuit bloque les ports SMTP). La clé Brevo doit avoir accès aux emails transactionnels.

Limites : 3 envois par visiteur en 10 minutes (en mémoire) et `CONTACT_DAILY_LIMIT` par jour.

## Erreurs

Toutes les erreurs sont au format ProblemDetail (`application/problem+json`), avec `status`, `detail`, `code` et, pour la validation, `errors`.

## Base de données

Flyway applique les migrations de `src/main/resources/db/migration` au démarrage. **Ne modifiez jamais une migration déjà appliquée** : ajoutez-en une nouvelle. `V3` insère le contenu initial.

## Tests

Les tests exigent un PostgreSQL **vierge et jetable** : certains vérifient le contenu initial et échouent sur une base déjà modifiée.

```bash
docker run -d --rm --name portfolio-testdb -p 127.0.0.1:55432:5432 \
  -e POSTGRES_PASSWORD=tmp -e POSTGRES_DB=portfolio postgres:17-alpine
DB_PORT=55432 DB_NAME=portfolio DB_USERNAME=postgres DB_PASSWORD=tmp ./mvnw test
docker stop portfolio-testdb
```

Aucun email réel n'est envoyé pendant les tests.

## Déploiement (Render et Neon)

1. Créer la base sur Neon, sans « connection pooling ».
2. Créer sur Render un service web à partir de ce dépôt (langage Docker).
3. Renseigner les variables ci-dessus, avec `SWAGGER_ENABLED=false`, un nouveau `JWT_SECRET` et `JAVA_TOOL_OPTIONS=-XX:MaxRAMPercentage=70`.
4. Health check : `/api/portfolio`.
