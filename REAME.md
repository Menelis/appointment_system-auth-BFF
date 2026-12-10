# Auth BFF (`registration-service`)

A Spring Boot Backend-for-Frontend (BFF) microservice that exposes public-facing authentication endpoints and orchestrates user onboarding and role provisioning against a **Keycloak** identity provider. The service runs on **port `9000`**.

---

## Overview

The service acts as a secure intermediary between external client applications and the central **Keycloak** identity provider. Specifically, the registration endpoint is exposed so that **external bank customers** can self-register through a controlled public API—creating their user accounts on the central identity provider without exposing the entire Keycloak server or its administrative APIs to the public internet.

Internally, `auth-bff` validates incoming registration requests, authenticates itself as a trusted service account via OAuth2, provisions the user in Keycloak, and assigns default customer permissions.

---

## Tech Stack & Dependencies

| Component | Version / Detail |
| :--- | :--- |
| **Java** | Java 25 |
| **Framework** | Spring Boot `4.1.2` (WebMVC, Actuator) |
| **Server Port** | `9000` |
| **Cloud / Config** | Spring Cloud `2025.1.4` (Config Server & HashiCorp Vault) |
| **Identity Provider** | Keycloak Admin REST API (via Spring HTTP Interface `@HttpExchange`) |
| **JWT Handling** | Auth0 `java-jwt` `4.6.2` |
| **Object Mapping** | MapStruct `1.6.3` & Lombok |
| **API Documentation** | SpringDoc OpenAPI `3.2.0` (`http://localhost:9000/swagger-ui.html`) |
| **Code Quality** | Maven Checkstyle (`custom_check_style.xml`) & Spotless (`palantirJavaFormat`) |

---

## Architecture & Core Flows

### 1. User Registration Flow (`POST /api/v1/auth/sign-up`)
When an external bank customer submits a registration payload, `AuthControllerV1` delegates to `UserService`, which executes a 4-step orchestration pipeline:
1. **Role Verification:** Queries Keycloak (`RoleService` -> `KeycloakApiClient.getRole`) to verify that the default `CUSTOMER` role exists in the target realm.
2. **User Creation:** Maps `RegisterUserRequest` to `UserRepresentationDto` via MapStruct and calls `POST /admin/realms/{realm}/users` in Keycloak.
3. **User Lookup:** Queries Keycloak (`GET /admin/realms/{realm}/users?username={email}&exact=true`) to retrieve the newly generated Keycloak user ID.
4. **Role Mapping:** Assigns the `CUSTOMER` realm role to the user (`POST /admin/realms/{realm}/users/{userId}/role-mappings/realm`). Throws a `ServiceException` (HTTP 500) if mapping fails.

### 2. Service-to-Service OAuth2 Token Management
`AccessTokenRepository` manages automated authentication with Keycloak's token endpoint (`/realms/{realm}/protocol/openid-connect/token`):
- **Thread-Safe Caching:** Uses double-checked locking (`synchronized` + `volatile`) to cache the active `WebToken` in memory across concurrent requests.
- **Proactive Expiration Checks:** Decodes the JWT using `JwtUtils` (`auth0/java-jwt`) before every request and automatically fetches a fresh token via `OAuth2TokenClient` when expired.

---

## API Reference

### Interactive API Documentation
Once the service is running locally, interactive API documentation is available at:
* **Swagger UI:** `http://localhost:9000/swagger-ui.html`
* **OpenAPI JSON Spec:** `http://localhost:9000/v3/api-docs`

### Register New User
* **Endpoint:** `POST http://localhost:9000/api/v1/auth/sign-up`
* **Required Headers:**
  * `X-Correlation-Id` (UUID) — Distributed tracing identifier propagated into the response.
* **Request Body (`RegisterUserRequest`):** Validated JSON payload containing user details (e.g., email/credentials).
* **Response (`UserResponseDto` - `200 OK`):**
  ```json
  {
    "success": true,
    "correlationId": "550e8400-e29b-41d4-a716-446655440000",
    "responseMessage": "User has been created successfully"
  }