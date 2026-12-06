# Deployment guide

## Cloud VM (AWS EC2, Azure VM or Google Compute Engine)

1. Provision a Linux VM with Docker and Compose installed. Restrict SSH to your administrator IP. Do not expose MySQL or Tomcat directly to the public internet.
2. Copy the repository to the VM, create a private `.env` from the example and restrict its file permissions (`chmod 600 .env`).
3. Run `docker compose up --build -d`; inspect `docker compose ps` and `docker compose logs app`.
4. Configure a reverse proxy on the VM with a valid TLS certificate and a domain pointing at the VM. Forward HTTPS traffic to `127.0.0.1:8080`; redirect HTTP to HTTPS. Configure trusted forwarded headers and Tomcat Secure session cookies before public use. Add rate limiting at the proxy.
5. Allow public TCP 443 only (and 80 if required for certificate renewal/redirect). Keep the database private.
6. Verify employee/admin authentication, ticket lifecycle and Excel export over HTTPS. Schedule encrypted database backups and test restoration.

For a managed MySQL database, initialize `db/schema.sql`, use the provider's TLS-enabled JDBC connection URL and restricted credentials, and run the application container with those environment variables instead of the Compose database service.

Account bootstrap variables should be removed from the running application configuration after successful provisioning. Rotate secrets through your database/account administration process. Do not commit secrets or real employee data. The provided Docker configuration is a local baseline; cloud resources, DNS, TLS, proxy and backups require operator setup. No deployment has been performed.
