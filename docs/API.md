# API Documentation

The REST API is fully self-documented via **springdoc-openapi**. Once the backend is running:

- Swagger UI: `http://localhost:8080/api/swagger-ui.html` (manual setup) or `http://localhost/swagger-ui/` (Docker Compose)
- Raw OpenAPI JSON: `http://localhost:8080/api/v3/api-docs`

Every endpoint, request/response schema, and validation constraint is generated directly from the code (`@Operation`/`@Tag` annotations, Bean Validation annotations, MapStruct DTOs), so it always matches the deployed backend — this document is a map of *what exists*, not a copy of the request/response bodies.

All routes are prefixed with `/api` (`server.servlet.context-path`). All list endpoints support pagination (`page`, `size`, `sort`) via Spring's `Pageable` and return a common `PageResponse<T>` envelope; single-resource responses are wrapped in `ApiResponse<T>` (`{ success, message, data }`).

## Authentication

`/auth` — register, login, refresh-token, forgot-password, reset-password, otp/generate, otp/verify, logout. Login returns a short-lived JWT access token (15 min default) plus a longer-lived refresh token (7 days default); the Angular app's `authInterceptor` attaches the access token and transparently refreshes on 401.

Role-based access control: **ADMIN**, **CUSTOMER**, **EMPLOYEE**, enforced via `@PreAuthorize` with fine-grained permission strings (e.g. `PRODUCT_MANAGE`, `SETTINGS_MANAGE`) mapped through the Role → Permission tables, editable at runtime from the admin Roles & Permissions page.

## Modules and their controllers

| Module | Base path | Notes |
|---|---|---|
| Auth | `/auth` | Public |
| Users (self-service) | `/users/me` | Profile, password change |
| Addresses | `/users/me/addresses` | Per-user shipping/billing addresses |
| Wishlist | `/users/me/wishlist` | Per-user |
| Categories | `/categories` | Public GET, admin-managed writes |
| Subcategories | `/subcategories` | Public GET, admin-managed writes |
| Brands | `/brands` | Public GET, admin-managed writes |
| Products | `/products` | Public GET with filter/sort/search query params (price range, brand, color, rating, featured/trending/new-arrival/best-seller flags); admin-managed writes |
| Inventory | `/inventory` | Admin only — stock levels per variant |
| Cart | `/cart` | Per-user |
| Coupons | `/coupons` | Public validate endpoint, admin-managed CRUD |
| Orders | `/orders` | Checkout, order history, cancel/return, `/orders/track` public tracking-by-number, admin order management + status transitions |
| Payments | `/payments` | Razorpay order creation + webhook/signature verification, COD |
| Reviews | `/reviews` | Public GET by product, authenticated create, admin moderation (approve/reject) |
| Notifications | `/notifications` | In-app notifications + admin broadcast |
| Banners | `/banners` | Homepage/marketing banners, admin-managed |
| CMS Pages | `/cms` | About/FAQ/Privacy/Terms/Return-Policy content, admin-managed |
| Email Templates | `/email-templates` | Admin-managed HTML templates with `{{placeholder}}` tokens, used by the email service |
| Settings | `/settings` | Admin-managed system key/value config (GST rate, shipping thresholds, support contacts, etc.) |
| Roles & Permissions | `/roles` | Admin-managed RBAC |
| User management | `/admin/users` | Admin — list/search/role-change/activate-deactivate |
| Dashboard | `/dashboard` | Admin analytics — sales, revenue, orders, top products, low stock |
| Audit logs | `/audit-logs` | Admin — read-only history of sensitive admin actions |
| Files | `/files` | Product/review image and invoice PDF upload + retrieval |

## Error format

Validation and business-rule errors return a consistent shape from `GlobalExceptionHandler`:

```json
{
  "success": false,
  "message": "Human-readable summary",
  "errors": { "fieldName": "constraint message" }
}
```

HTTP status codes follow convention: `400` validation, `401` unauthenticated, `403` forbidden (role/permission), `404` not found, `409` conflict (e.g. duplicate email, coupon already used), `500` unexpected.
