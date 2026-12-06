# IT Helpdesk & Ticket Management System
[![CI](https://github.com/Kdwivedi001/it-helpdesk-ticket-management-system/actions/workflows/ci.yml/badge.svg)](https://github.com/Kdwivedi001/it-helpdesk-ticket-management-system/actions)

A Java-based internal service desk for registering, assigning, prioritizing and tracking technical support requests. Employees have a private ticket workspace; administrators manage the shared queue, monitor ticket volumes and export Excel reports.

## Features

- Employee and administrator authentication with BCrypt password hashing and session-based role authorization.
- Technical complaint registration, ticket assignment to administrators, four priority levels and four workflow statuses.
- Role-scoped dashboard with ticket counts and client-side search.
- Administrator-only Excel workbook export with ticket register and status summary.
- MySQL persistence, prepared statements, CSRF tokens, output escaping and session rotation.
- Docker-based deployment configuration and GitHub Actions build workflow.

## Technology stack

Java 17, OOP, Jakarta Servlets, JSP, JDBC, MySQL 8.4, SQL, HTML5, CSS3, JavaScript, Apache POI (Microsoft Excel .xlsx), Maven, Tomcat 10.1, Docker and GitHub Actions.

## Architecture

```mermaid
flowchart LR
    A[Employee / Admin browser] --> B[JSP and Servlet controller]
    B --> C[Repository / JDBC]
    C --> D[(MySQL)]
    B --> E[Apache POI Excel export]
```

## Quick start (Docker)

Prerequisites: Docker Engine or Docker Desktop with Compose v2.

1. Clone or extract this repository.
2. Copy `.env.example` to `.env` (`cp .env.example .env` on Linux/macOS or `Copy-Item .env.example .env` in PowerShell).
3. Replace all placeholder passwords with distinct strong passwords (account passwords: at least 12 characters and at most 72 UTF-8 bytes).
4. Run `docker compose up --build -d`.
5. Visit http://localhost:8080 and sign in using the configured employee or admin credentials.

The database schema initializes on the first creation of the MySQL volume. Account provisioning occurs during servlet startup; existing accounts are not overwritten by environment changes. For disposable local data only, `docker compose down -v` resets the database (permanently deletes tickets and accounts).

## Manual setup

Install Java 17, Maven, MySQL and Tomcat 10.1. Create the `helpdesk` database and a restricted database account, then run `db/schema.sql` against that database. Set `DB_URL` (for example `jdbc:mysql://localhost:3306/helpdesk`), `DB_USER`, `DB_PASSWORD` and the four account provisioning variables from `.env.example` in the Tomcat process environment. Run `mvn clean verify` and deploy `target/ROOT.war` into Tomcat's webapps directory. Start Tomcat and open the application. Do not deploy over an existing ROOT application without backing it up.

## Workflow and access

| Action | Employee | Admin |
|---|---|---|
| Register complaint | Yes | No |
| View tickets | Own only | All |
| Assign ticket / change priority or status | No | Yes |
| Export Excel | No | Yes |

Statuses: OPEN, IN_PROGRESS, RESOLVED, CLOSED. Administrators may change between statuses, including reopening. Assignment targets are administrators. Dashboard counts reflect the current visible queue; historical SLA or response-time metrics are not implemented.

## Repository layout

- `src/main/java/com/helpdesk/` — models, controller, JDBC repository, security helpers
- `src/main/webapp/` — JSP views and static assets
- `src/test/` — unit tests
- `db/schema.sql` — relational schema
- `docs/` — deployment and verification guides
- `Dockerfile`, `compose.yaml` — container build and local orchestration
- `.github/workflows/ci.yml` — automated Maven verification on GitHub

## Deployment

See [Cloud deployment](docs/DEPLOYMENT.md) for a VM-based deployment path. No public cloud instance is provisioned by this repository.

## Verification and limitations

Run `mvn verify` and follow the [manual acceptance checklist](docs/TESTING.md). The source was prepared and statically reviewed; a live Maven build, database integration test and cloud deployment have not been executed in the creation environment. This is a portfolio implementation, not a production-certified service. Before public exposure, add HTTPS, secure cookies, login rate limiting, centralized monitoring, backups, account lifecycle management, and dependency/security scanning. The current dashboard and export load the visible ticket set into memory; add pagination and streaming exports for large deployments.

## License

MIT — see [LICENSE](LICENSE).
