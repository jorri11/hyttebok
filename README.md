# hyttebok

A small, self-hosted, privacy-friendly web analytics tool, inspired by Plausible.

- **Backend:** Kotlin + Ktor, SQLite (Exposed + Flyway migrations)
- **Frontend:** SvelteKit (static SPA) + Tailwind
- **Deploy:** a single Docker image. Ktor serves the API, the tracking script and the built dashboard from one origin.

## How it fits together

```
https://hyttebok.sneisen.tech
├── /              → dashboard (SvelteKit SPA, served by Ktor)
├── /app/*         → dashboard API (session cookie auth)
├── /js/script.js  → tracking script
└── /event         → event ingest (CORS open to any origin)
```

Because the dashboard and API share an origin, the `/app` API needs no CORS and the session cookie works without `SameSite=None`.

## Tracking a site

1. Log in to the dashboard and add a site to get its site ID.
2. Add the script to the site's `<head>`:

   ```html
   <script
     src="https://hyttebok.sneisen.tech/js/script.js"
     data-site-id="YOUR_SITE_ID"
     defer
   ></script>
   ```

The script posts page views to `/event` on the same origin it was loaded from.

## Local development

**Prerequisites:** JDK 21, Node 22, pnpm.

Create `backend/.env`:

```sh
SESSION_ENCRYPT_KEY=...   # openssl rand -hex 16  (AES key: 16, 24 or 32 bytes)
SESSION_SIGN_KEY=...      # openssl rand -hex 32
ADMIN_PASSWORD_HASH=...   # bcrypt hash, see "Admin password" below
HASH_SALT=...             # openssl rand -hex 32, see "Visitor hashing" below
KTOR_DEV=true             # optional: enables Ktor development mode
```

Run the backend and the frontend in two terminals:

```sh
cd backend && ./run.sh        # http://localhost:8080
cd frontend && pnpm install && pnpm dev   # http://localhost:5173
```

Use the dashboard on `localhost:5173`. Vite proxies `/app`, `/event` and `/js` to the backend, so dev behaves like production (one origin).

To run the full app from Ktor alone, build the frontend first (`pnpm build`). Ktor serves `../frontend/build` by default, which you can override with `FRONTEND_DIR`.

The SQLite database lives in `backend/data/hyttebok.db` and is created on first start. Migrations are in `backend/src/main/resources/db/migration`.

## Admin password

There's a single admin user, and only the bcrypt hash of its password is stored (`ADMIN_PASSWORD_HASH`). To generate a hash, set the password in `backend/src/main/kotlin/utils/GenerateAdminPassHash.kt`, run `genPassHash()`, and copy the printed hash. Don't commit the password.

## Visitor hashing

No cookies, and no raw IPs are stored. To count unique visitors, each event stores a `visitor_hash`:

```
sha256(ip | user-agent | site-id | HASH_SALT | date-utc)
```

- **The date** makes the hash change every day, so a visitor can't be followed across days.
- **The site ID** means the same visitor gets a different hash on each site.
- **`HASH_SALT`** is a secret, so nobody with the database can recompute hashes by guessing IPs. Use a long random value (`openssl rand -hex 32`), keep it out of git, and use a different value in production than in dev.

Changing `HASH_SALT` doesn't break anything, but visitors seen earlier that day get counted as new.

## Docker

```sh
docker build -t hyttebok .
docker run --rm -p 8080:8080 \
  --env-file backend/.env \
  -v hyttebok-data:/app/data \
  hyttebok
```

The Dockerfile is a three-stage build: frontend (Node + pnpm) → backend fat jar (Gradle `buildFatJar`) → slim JRE runtime. The database is stored in `/app/data`, so always mount a volume there.

> **Note:** `build.gradle.kts` configures `shadowJar` with `duplicatesStrategy = INCLUDE` + `mergeServiceFiles()`. Without this, the fat jar loses Flyway's SQLite plugin and the app fails at startup with _"No Flyway database plugin found"_.
