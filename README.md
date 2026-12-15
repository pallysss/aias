# AIAS – reactive microservices platform

| Module | Port | Role |
|---|---|---|
| `aias-model-lib` | – | Shared JAR: `UserDTO`, `CreateUserRequest`, `UpdateUserRequest`, `ApiResponse<T>`, `PageResponse<T>`, validation annotations, error codes |
| `aias-auth-service` | 8081 | JWT issuer (RS256): `POST /api/auth/login`, `POST /oauth2/token`, `GET /.well-known/jwks.json`; R2DBC + PostgreSQL; seeds `admin` / `Admin@123` |
| `aias-user-service` | 8082 | User CRUD (WebFlux + R2DBC), OAuth2 resource server, auto `schema.sql` + `data.sql` |
| `aias-api-gateway` | 8080 | Spring Cloud Gateway (WebFlux), JWT validation, CORS for `http://localhost:5173`, forwards `X-User-Id` / `X-User-Roles` |
| `dashboard` | 5173 | React + Vite + TypeScript + Tailwind admin UI |

Stack: Java 25, Spring Boot 4.2.0, Spring Cloud 2026.0.0 (Paddington), PostgreSQL 17, Spring Data R2DBC. No servlet/Tomcat/JPA/JDBC anywhere.

## Prerequisites
- JDK 25, Maven 3.9.9+, Docker (for PostgreSQL), Node.js 22+ (Vite 8 needs 20.19+ / 22.12+)
- Eclipse: 2025-12 (4.38) or newer for Java 25, with JDK 25 selected under *Preferences > Java > Installed JREs*

## Run it
```bash
# 1. PostgreSQL 17 (creates aias_auth_db and aias_user_db; user aias / aias123)
docker compose up -d
docker compose ps          # wait until STATUS shows "healthy"

# 2. Build everything (installs aias-model-lib into ~/.m2 for the services)
mvn clean install -DskipTests

# 3. Start the services, each in its own terminal, in this order
mvn -pl aias-auth-service spring-boot:run     # :8081
mvn -pl aias-user-service spring-boot:run     # :8082
mvn -pl aias-api-gateway  spring-boot:run     # :8080

# 4. Dashboard
cd dashboard
npm install
npm run dev                                   # http://localhost:5173
```

**Eclipse:** *File > Import > Maven > Existing Maven Projects*, pick the repository root, tick all modules, then run `mvn clean install` once (Run As > Maven build, goals `clean install`). Start each `*Application` class via *Run As > Java Application* or `spring-boot:run`.

## Verify the User CRUD flow
1. Open http://localhost:5173 and sign in with `admin` / `Admin@123`.
2. The **User** menu lists the 5 seeded users. Try the search box and the pagination controls.
3. **Create user**: submit empty fields to see client-side validation, then create one; a success toast appears.
4. Create the same username again to see the 409 error toast from the API.
5. **Edit** a row, change the role or status, save.
6. **Delete** a row and confirm.

Or with curl:
```bash
TOKEN=$(curl -s localhost:8080/api/auth/login -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"Admin@123"}' | python3 -c 'import sys,json;print(json.load(sys.stdin)["data"]["accessToken"])')

curl -s "localhost:8080/api/users?search=ali&page=0&size=5" -H "Authorization: Bearer $TOKEN"
curl -s -X POST localhost:8080/api/users -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"username":"new.user","email":"new.user@aias.example","fullName":"New User","role":"ROLE_USER","status":"ACTIVE"}'
curl -s -X PUT localhost:8080/api/users/1 -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"email":"alice.johnson@aias.example","fullName":"Alice J.","role":"ROLE_ADMIN","status":"ACTIVE"}'
curl -s -X DELETE localhost:8080/api/users/6 -H "Authorization: Bearer $TOKEN"
curl -i localhost:8080/api/users            # 401 without a token
```

## API summary
| Method | Path | Who |
|---|---|---|
| POST | `/api/auth/login` `{username,password}` | public |
| POST | `/oauth2/token` (form: `grant_type=password&username=..&password=..`) | public |
| GET | `/.well-known/jwks.json` | public |
| GET | `/api/users?search=&page=0&size=10`, `/api/users/{id}` | any authenticated role |
| POST / PUT / DELETE | `/api/users`, `/api/users/{id}` | `ROLE_ADMIN` |

All responses use the `ApiResponse` envelope: `success`, `message`, `data`, `errorCode`, `errors[]`, `timestamp`.

## Configuration
Everything has a working default; override with environment variables: `DB_HOST`, `DB_PORT`, `DB_USER`, `DB_PASSWORD`, `AIAS_JWT_ISSUER`, `AIAS_JWK_SET_URI`, `AIAS_JWT_EXPIRATION_SECONDS` (3600), `AIAS_ADMIN_USERNAME`, `AIAS_ADMIN_PASSWORD`, `AIAS_CORS_ALLOWED_ORIGINS`, `AIAS_AUTH_SERVICE_URL`, `AIAS_USER_SERVICE_URL`. The dashboard reads `VITE_API_BASE_URL` (see `dashboard/.env.example`).

## Design notes
- The auth service signs tokens with a 2048-bit RSA key generated at startup, so restarting it invalidates existing tokens (users are sent back to the login page). Persist the key if you need tokens to survive restarts.
- Usernames and emails are stored lower-case. Records in the user service (`users`) are domain data; only `admin` (in `aias_auth_db`) can sign in. Linking user records to login credentials is a separate feature.
- BCrypt and RSA signing run on `Schedulers.boundedElastic()` so Netty event-loop threads are never blocked.

## Troubleshooting
- `Port 5432 already in use`: stop your local PostgreSQL or change the host port in `docker-compose.yml` and set `DB_PORT`.
- Database `aias_user_db` missing: the init script only runs on a fresh volume. Run `docker compose down -v && docker compose up -d`.
- 401 on every call after restarting the auth service: sign in again (new signing key).
- CORS errors in the browser: open the dashboard on `http://localhost:5173` (not another port) or set `AIAS_CORS_ALLOWED_ORIGINS`.
