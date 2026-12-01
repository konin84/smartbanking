# VPS deployment — smartbanking (bankapp)

Its own Docker Compose stack on devhome-prod-01 (Contabo, Ubuntu 24.04, 13.140.154.238),
separate from chequefraudalert, which calls it.

```
chequefraudalert's django ──► http://bankapp:2027 ──► bankapp (Docker) ──► host PostgreSQL :5432
                         (shared bank-internal network)
Internet ──► https://bank.13-140-154-238.sslip.io (host Nginx :443) ──► 127.0.0.1:8027 ──► bankapp
```

- **Public over HTTPS only**, through the host Nginx (`nginx/bankapp-*.conf`, step 6).
  Registration needs an admin token, and the account and signature lookups only answer
  chequefraudalert's key or a staff token. Nginx limits login attempts per address.
- **Database:** `smartbankingcbs_db` on the VPS's native PostgreSQL, owned by `akonin`.

Layout:

```
/opt/devhome/smartbanking/
├── app/        # this repo, branch main — compose runs from ./deploy
└── backups/    # deploy/backup.sh output and log
```

---

## 1. The shared network (once per VPS)

chequefraudalert's Django container and this one talk over a private Docker network. Its
subnet must be inside `172.16.0.0/12`: that's the range PostgreSQL's `pg_hba.conf` and the
firewall accept database connections from (chequefraudalert's `setup-host-postgres.sh`).

```bash
docker network create bank-internal
docker network inspect bank-internal -f '{{(index .IPAM.Config 0).Subnet}}'
```

The second line must print an address starting with `172.16.` to `172.31.`. If it starts with
`192.168.` (Docker runs out of 172 ranges when many stacks share a VPS), recreate it with a free
172 subnet. To list the ones already taken:

```bash
docker network inspect $(docker network ls -q) -f '{{.Name}} {{range .IPAM.Config}}{{.Subnet}}{{end}}'
docker network rm bank-internal && docker network create --subnet 172.29.250.0/24 bank-internal
```

Pick a `/24` that overlaps none of the listed subnets.

## 2. Get the code

```bash
sudo mkdir -p /opt/devhome/smartbanking/backups && sudo chown -R akonin:akonin /opt/devhome/smartbanking
git clone -b main https://github.com/konin84/smartbanking.git /opt/devhome/smartbanking/app
```

## 3. Secrets

```bash
cd /opt/devhome/smartbanking/app/deploy
cp .env.example .env && chmod 600 .env
nano .env
```

`BANKAPP_API_KEY` must be the same value as in chequefraudalert's `.env`.

## 4. Start

```bash
docker compose up -d --build
docker compose logs -f bankapp     # Ctrl+C to stop following
curl -I http://127.0.0.1:8027/swagger-ui/index.html    # → 200
```

## 5. Backups

```bash
crontab -e
# add:
40 2 * * * /opt/devhome/smartbanking/app/deploy/backup.sh >> /opt/devhome/smartbanking/backups/backup.log 2>&1
```

Restore: `pg_restore -h 127.0.0.1 -U akonin -d smartbankingcbs_db --clean --no-owner /opt/devhome/smartbanking/backups/<file>.dump`.

## 6. HTTPS at https://bank.13-140-154-238.sslip.io

Until a real domain exists (planned for January), the bank uses a free sslip.io name: anything
ending in `13-140-154-238.sslip.io` resolves to this VPS, with no registration. It gets a normal
90-day Let's Encrypt certificate from the Certbot already on the VPS, whose timer also renews it.
Port 443 is shared with the other sites by name; port 2027 stays closed.

**Before this step**, make sure no account has a password that ever appeared in this public
repository (the old seeded `admin12345`, for example): the login becomes reachable from anywhere.

```bash
cd /opt/devhome/smartbanking/app/deploy
# 1. Port 80 for the name, so Let's Encrypt can check it
sudo mkdir -p /var/www/certbot
sudo cp nginx/bankapp-http.conf /etc/nginx/sites-available/bankapp-http
sudo ln -sf /etc/nginx/sites-available/bankapp-http /etc/nginx/sites-enabled/bankapp-http
sudo nginx -t && sudo systemctl reload nginx
# 2. The certificate (asks for an email for expiry notices)
read -rp "Email for Let's Encrypt expiry notices: " LE_EMAIL
sudo certbot certonly --non-interactive --agree-tos -m "$LE_EMAIL" --webroot --webroot-path /var/www/certbot \
  -d bank.13-140-154-238.sslip.io --keep-until-expiring --deploy-hook "systemctl reload nginx"
# 3. HTTPS
sudo cp nginx/bankapp-tls.conf /etc/nginx/sites-available/bankapp-tls
sudo ln -sf /etc/nginx/sites-available/bankapp-tls /etc/nginx/sites-enabled/bankapp-tls
sudo nginx -t && sudo systemctl reload nginx
sudo ufw allow 443/tcp
docker compose up -d
```

`docker compose up -d` applies `SERVER_FORWARD_HEADERS_STRATEGY`, so Swagger's "Try it out"
calls the https address. Then, from any computer:

- https://bank.13-140-154-238.sslip.io/swagger-ui/index.html
- Postman: `base_url` = `https://bank.13-140-154-238.sslip.io`

`http://bank.13-140-154-238.sslip.io/...` redirects to https.

**If Certbot refuses with "too many certificates already issued for sslip.io":** sslip.io isn't
on the Public Suffix List, so all its users share Let's Encrypt's weekly limit for it. Use a free
DuckDNS name instead (each one has its own limit), replacing the name in both `nginx/bankapp-*.conf`
files and the command above.

**Moving to the real domain:** replace the name in both `nginx/bankapp-*.conf` files, rerun this
step with it, and update the clients' `base_url`.

To take the bank off the internet again: `sudo rm /etc/nginx/sites-enabled/bankapp-tls
/etc/nginx/sites-enabled/bankapp-http`, then `sudo nginx -t && sudo systemctl reload nginx`.

## Reaching it through an SSH tunnel

Works whether or not the public name is set up:

```bash
ssh -i ~/.ssh/devhome_vps -L 2027:127.0.0.1:8027 akonin@13.140.154.238
```

Then `http://localhost:2027` — Swagger at http://localhost:2027/swagger-ui/index.html.

## Updating

```bash
cd /opt/devhome/smartbanking/app && git pull
cd deploy && docker compose up -d --build
```

Only this stack restarts. chequefraudalert keeps running; it can't reach the bank for the
few seconds bankapp takes to start, and treats that as "bank unavailable" (manual review),
never as a missing account.

---

## One-time: moving out of chequefraudalert's stack

Until this change, bankapp ran inside chequefraudalert's Compose stack, from
`/opt/devhome/chequefraudalert/smartbanking`. Follow chequefraudalert's
`deploy/README.md`, "Separating bankapp": it moves this repo here, creates the network,
and switches both stacks over.
