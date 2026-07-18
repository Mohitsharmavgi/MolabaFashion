# Suvastra — Premium Ethnic Fashion E-Commerce Platform

> Enterprise-grade full-stack e-commerce platform for premium ethnic fashion, built with Angular 18 + Angular Material, Spring Boot 3 (Java 21), and MySQL 8.
>
> Design/UX is *inspired* by the shopping-experience conventions of top Indian ethnic-fashion retailers. No third-party branding, logos, images, or copy are used — "Suvastra" is an original placeholder brand name, trivially renamed via a handful of config values and UI strings.

## Features

**Storefront**: sticky header with mega menu, hero banner slider, category cards, trending/new-arrival/best-seller/featured product rails, festival collection & offers section, product listing with filter/sort/search, product detail with variant selection and reviews, cart, multi-step checkout (address, Razorpay/COD payment, GST/shipping breakdown), order tracking, wishlist, customer reviews, newsletter signup.

**Account**: JWT auth (register/login/refresh/forgot-password/reset/OTP verification, "remember me"), profile, order history + details + invoice download, address book, wishlist, notifications.

**Admin panel**: dashboard analytics (charts), product/category/subcategory/brand/inventory management, order management + returns/exchanges, customer directory, coupons, review moderation, banner & CMS page management, email templates, notifications broadcast, sales reports, role/permission management, user management, system settings.

**Backend**: layered Controller → Service → Repository architecture, DTO + MapStruct mapping, Spring Security with JWT + fine-grained permission-based authorization, Bean Validation, global exception handling, Swagger/OpenAPI docs, real Razorpay + JavaMailSender integrations wired for sandbox/test mode, PDF invoice generation, audit logging.

## Structure

```
suvastra-ecommerce/
├── frontend/     Angular 18 workspace — core/shared/feature modules, standalone components, Signals
├── backend/      Spring Boot 3 / Java 21 REST API — Maven multi-package layered architecture
├── database/     MySQL 8 schema.sql + seed.sql (35 tables, full FK/index constraints)
├── deployment/   Dockerfiles, nginx.conf, docker-compose.yml, .env.sample
└── docs/         Installation guide, API documentation
```

## Quick start

```bash
cd deployment
cp .env.sample .env   # set JWT_SECRET at minimum
docker compose --env-file .env up -d --build
```

Then open `http://localhost` (storefront/admin) and `http://localhost:8025` (sandbox email inbox). Full instructions, manual (non-Docker) setup, and default seeded credentials: **[docs/INSTALLATION.md](docs/INSTALLATION.md)**.

API reference and module map: **[docs/API.md](docs/API.md)**.

## Tech stack

| Layer | Stack |
|---|---|
| Frontend | Angular 18, Angular Material, TypeScript, SCSS, RxJS, Reactive Forms, Signals |
| Backend | Java 21, Spring Boot 3.3, Spring Security (JWT), Spring Data JPA, Maven, Lombok, MapStruct |
| Database | MySQL 8 |
| Integrations | Razorpay (sandbox), SMTP/JavaMailSender (sandbox via MailHog) |
| Deployment | Docker, Docker Compose, Nginx |

## Known limitations

- Razorpay and SMTP are wired against real SDKs/interfaces but ship with placeholder sandbox credentials — see [docs/INSTALLATION.md](docs/INSTALLATION.md#payments--email--sandbox-mode) to plug in your own test keys.
- Built and verified via `mvn compile`/`mvn test` (backend, H2 in-memory) and `ng build` (frontend) in this environment, which has no MySQL server, Docker daemon, or browser automation available — the Docker Compose stack and full click-through user flows have not been executed end-to-end here and should be smoke-tested before any real deployment.
