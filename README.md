# Eurogrip Connect: backend

JSON API for Eurogrip Connect, a mobile-first app connecting Eurogrip with independent mechanic and puncture shops across India. Java 17, Spring Boot 3.3.5, PostgreSQL, Flyway. It is a **working demo**: read [Before real use](#before-real-use) first.

The web app that uses this API is in [EUROGRIP_FE](https://github.com/lakshanaravi1610-tech/EUROGRIP_FE).

## Requirements

- Java 17+
- Maven 3.9+
- PostgreSQL (local or Supabase)

## Run locally

Create a PostgreSQL database named `eurogrip_connect`, then:

```powershell
$env:DATABASE_URL = "jdbc:postgresql://localhost:5432/eurogrip_connect"
$env:DATABASE_USERNAME = "postgres"
$env:DATABASE_PASSWORD = "<your-database-password>"
$env:EUROGRIP_ADMIN_PHONES = "+919876543210"
$env:EUROGRIP_ADMIN_PASSWORD = "<a-password-of-at-least-8-characters>"
mvn spring-boot:run
```

The API runs on port 8080 (set `SERVER_PORT` to change it) and Flyway migrates the database on startup. Shops sign up and sign in with a mobile number and a password. `EUROGRIP_ADMIN_PHONES` accepts a comma-separated list of admin numbers; they sign in with `EUROGRIP_ADMIN_PASSWORD` and cannot be taken through sign-up. If the admin password is not set, admin sign-in is off. If it is shorter than 8 characters, the app does not start.

For document uploads, see [Cloud Vault setup](docs/cloud-vault-setup.md). Never expose the service-role key to the browser or commit credentials.

## Test and package

```powershell
mvn test
mvn package
java -jar target/eurogrip-connect-0.1.0-SNAPSHOT.jar
```

## Deploying

The `Dockerfile` builds and runs the API on hosts such as [Render](https://render.com/docs/docker). Docker is not needed to run it locally. The image listens on `PORT` (or `SERVER_PORT`, default 8080) and uses Indian time, because sales dates follow the server time zone.

- Set `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, `EUROGRIP_ADMIN_PHONES` and `EUROGRIP_ADMIN_PASSWORD` on the host. `DATABASE_URL` may be the address exactly as the host gives it (`postgresql://user:password@host/database`), which also supplies the user and password, or a `jdbc:postgresql://` address with the other two set.
- The frontend must reach this API under `/api` on its own address (the host forwards the requests), over HTTPS.
- Sessions are held in memory, so a restart signs everyone out.

## API

All endpoints are under `/api` and use the session cookie. Unsafe requests need a CSRF token from `GET /api/auth/csrf`.

| Area | Endpoints |
| --- | --- |
| Sign-in | `/auth/csrf`, `/auth/sign-up`, `/auth/sign-in`, `/auth/me`, `/auth/logout` |
| Shop | `/tyres`, `/sales`, `/sales/summary`, `/customers`, `/orders`, `/orders/{id}`, `/shop-profile`, `/subscription`, `/subscription/request` |
| Rewards and community | `/rewards`, `/rewards/balance`, `/rewards/{id}/redemptions`, `/reward-redemptions`, `/leaderboard`, `/referrals/me` |
| Cloud Vault | `/vault/status`, `/vault/documents`, `/vault/documents/{id}` |
| Admin | `/admin/analytics`, `/admin/tyres`, `/admin/orders`, `/admin/rewards`, `/admin/reward-redemptions`, `/admin/subscriptions`, `/admin/subscriptions/plan`, `/admin/economics` |

Keep business logic and role checks in the services; controllers stay thin. Do not edit existing Flyway migrations; add new ones.

## Before real use

These gaps are known and not yet fixed:

1. Phone numbers are not verified: anyone can sign up with a number they do not own.
2. There is no way to reset a forgotten password.
3. Row-level security is likely bypassed: there is no `app_users` insert or update policy and no `FORCE ROW LEVEL SECURITY`.
4. Removing a number from `EUROGRIP_ADMIN_PHONES` stops new sign-ins but keeps the admin role, and sessions already open stay signed in until restart or expiry.
5. Orders cannot be cancelled to release reserved stock.
6. The limit of 5 sign-in attempts in 15 minutes is held in memory, per server.

Sales are self-reported: points are capped by delivered orders, but the sale is not proven.

## Documentation

- [Cloud Vault and private document storage](docs/cloud-vault-setup.md)
- [Budget assumptions and phased rollout](docs/budget-and-rollout.md)
