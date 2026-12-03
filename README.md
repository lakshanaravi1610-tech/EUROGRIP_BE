# Eurogrip Connect

Eurogrip Connect is a mobile-first B2B Progressive Web App connecting Eurogrip with independent mechanic and puncture shops across India. It uses Java 17, Spring Boot, Thymeleaf, PostgreSQL, and a small vanilla-JavaScript offline client. Node.js and npm are not required.

## Features

- Separate mechanic and Eurogrip admin roles with phone OTP sign-in.
- Mechanic dashboard, tyre catalogue, orders, sales, subscriptions, leaderboard, rewards, referrals, and Cloud Vault.
- Admin analytics, inventory, order and subscription management, rewards, and program economics.
- Installable PWA with offline sales/order queueing and later synchronization.
- English, Hindi, and Tamil UI and voice assistance.

## Requirements

- Java 17+
- Maven 3.9+
- PostgreSQL (local or Supabase)

## Run locally

Create a PostgreSQL database named `eurogrip_connect`, then set the connection variables in the terminal running the app:

```powershell
$env:DATABASE_URL = "jdbc:postgresql://localhost:5432/eurogrip_connect"
$env:DATABASE_USERNAME = "postgres"
$env:DATABASE_PASSWORD = "<your-database-password>"
$env:EUROGRIP_ADMIN_PHONES = "+919876543210"
```

`EUROGRIP_ADMIN_PHONES` accepts a comma-separated list of admin phone numbers. If Supabase Auth is not configured, development OTP is `123456`.

Run tests and start the application:

```powershell
mvn test
mvn spring-boot:run
```

Open [http://localhost:8080/login](http://localhost:8080/login). Choose the mechanic or admin role on the login page; role access is enforced by Spring Security.

Database migrations run automatically through Flyway. Configure `SUPABASE_URL` and `SUPABASE_ANON_KEY` to use Supabase phone authentication. For Cloud Vault document uploads, also configure `SUPABASE_STORAGE_BUCKET` and `SUPABASE_SERVICE_ROLE_KEY`, and create a private Storage bucket. Never expose the service-role key to the browser or commit credentials. See [Cloud Vault setup](docs/cloud-vault-setup.md).

## Documentation

- [Cloud Vault and private document storage](docs/cloud-vault-setup.md)
- [Budget assumptions and phased rollout](docs/budget-and-rollout.md)
