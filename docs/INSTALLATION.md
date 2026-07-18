# Installation Guide

Two ways to run Suvastra locally: **Docker Compose** (one command, recommended) or **manual setup** (run MySQL/backend/frontend yourself — better for active development).

## Option A — Docker Compose

Requires Docker Desktop (or Docker Engine + Compose plugin) only.

```bash
cd deployment
cp .env.sample .env
# Edit .env — at minimum set JWT_SECRET to a random 256-bit+ value:
#   openssl rand -base64 64

docker compose --env-file .env up -d --build
```

This starts four containers:

| Service    | Purpose                                   | Exposed on            |
|------------|--------------------------------------------|------------------------|
| `mysql`    | MySQL 8, auto-seeded from `database/*.sql` | `localhost:3306`      |
| `backend`  | Spring Boot REST API                       | `localhost:8080`      |
| `frontend` | Nginx serving the Angular build + API proxy| `localhost:80`        |
| `mailhog`  | Sandbox SMTP catcher + web UI              | `localhost:8025` (UI) |

Open **http://localhost** for the storefront and admin panel (`/admin`), and **http://localhost:8025** to view emails the app sends (OTP codes, order confirmations, password resets) since no real SMTP provider is configured by default.

Backend Swagger UI: **http://localhost/swagger-ui/**

To stop: `docker compose down` (add `-v` to also drop the MySQL volume and re-seed from scratch next time).

## Option B — Manual setup

### Prerequisites

- Java 21 (JDK)
- Maven 3.9+ (or use the bundled `backend/mvnw`)
- Node.js 20+ and npm
- MySQL 8

### 1. Database

```bash
mysql -u root -p -e "CREATE DATABASE suvastra_ecommerce CHARACTER SET utf8mb4;"
mysql -u root -p suvastra_ecommerce < database/schema.sql
mysql -u root -p suvastra_ecommerce < database/seed.sql
```

### 2. Backend

```bash
cd backend
cp .env.sample .env   # then export the values, or set them in your shell/IDE run config
./mvnw spring-boot:run
```

Defaults (see `src/main/resources/application-dev.yml`) assume MySQL on `localhost:3306`, user `root` / password `root`. Override via environment variables listed in `backend/.env.sample` if yours differ.

The API listens on **http://localhost:8080/api**, docs at **http://localhost:8080/api/swagger-ui.html**.

For a quick local SMTP catcher instead of a real provider:
```bash
docker run -d -p 1025:1025 -p 8025:8025 mailhog/mailhog
```

### 3. Frontend

```bash
cd frontend
npm install
npm start   # ng serve, http://localhost:4200
```

`src/environments/environment.ts` already points at `http://localhost:8080/api` for local dev — no proxy config needed.

## Default seeded accounts

All seed users share the password **`password`** (BCrypt-hashed in `database/seed.sql`) — change or remove before any non-local use.

| Email                  | Role     |
|------------------------|----------|
| `admin@suvastra.local` | ADMIN    |

Additional CUSTOMER/EMPLOYEE seed accounts are listed in `database/seed.sql`.

## Payments & email — sandbox mode

- **Razorpay**: wired against the real Razorpay Java SDK, but `RAZORPAY_KEY_ID`/`RAZORPAY_KEY_SECRET` default to placeholders. Sign up for a free Razorpay account and swap in your **test mode** keys (dashboard → Settings → API Keys) to exercise the full checkout flow; orders/payments won't actually capture money in test mode.
- **Email**: wired against real `JavaMailSender`/SMTP. Point `SMTP_HOST`/`SMTP_PORT` at MailHog (default in Docker Compose) to inspect OTP, welcome, and order-status emails without a real mail provider, or at your own SMTP relay's credentials for real delivery. A local `.env` (gitignored, not checked in) can hold real Gmail SMTP credentials (`smtp.gmail.com:587`, an account App Password) for actually-delivered sandbox testing — see `backend/.env.sample` / `deployment/.env.sample` for the shape.

## Troubleshooting

- **Backend fails to start with a Flyway/Hibernate validation error**: the schema wasn't loaded (or is out of date) before the app started. Re-run `database/schema.sql` — `ddl-auto` is set to `validate`, not `update`, so the app never mutates the schema itself.
- **Frontend shows CORS errors**: confirm `CORS_ALLOWED_ORIGINS` on the backend includes the exact origin the frontend is served from (scheme + host + port).
- **File uploads/product images don't load**: confirm `UPLOAD_BASE_URL` matches how the frontend actually reaches the backend (through the Nginx `/files/` proxy in Docker, or directly at `:8080/api/files` in manual dev).
