# VPS deployment — smartbanking (bankapp)

Its own Docker Compose stack on devhome-prod-01 (Contabo, Ubuntu 24.04, 13.140.154.238),
separate from chequefraudalert, which calls it.

```
chequefraudalert's django ──► http://bankapp:2027 ──► bankapp (Docker) ──► host PostgreSQL :5432
                         (shared bank-internal network)
Your PC ──SSH tunnel──► 127.0.0.1:8027 ──► bankapp            (Swagger, Postman)
```

- **Nothing is public.** smartbanking has no frontend, and its account and signature lookups
  only answer chequefraudalert's key or a staff token. Port 2027 stays closed on the VPS.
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

## Reaching it from your PC

```bash
ssh -L 8027:127.0.0.1:8027 akonin@13.140.154.238
```

Then http://localhost:8027/swagger-ui/index.html. The Postman collection in this repo uses
`http://localhost:2027`: for it, tunnel with `-L 2027:127.0.0.1:8027` instead.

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
