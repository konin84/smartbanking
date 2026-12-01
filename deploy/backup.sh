#!/bin/bash
# Nightly pg_dump of the bank database (VPS-native Postgres), kept for $KEEP_DAYS days.
# Cron (crontab -e):
#   40 2 * * * /opt/devhome/smartbanking/app/deploy/backup.sh >> /opt/devhome/smartbanking/backups/backup.log 2>&1
set -euo pipefail

DEPLOY_DIR="$(cd "$(dirname "$0")" && pwd)"
# /opt/devhome/smartbanking/backups — next to app/, inside this app's own folder
BACKUP_DIR="${BACKUP_DIR:-$(cd "$DEPLOY_DIR/../.." && pwd)/backups}"
KEEP_DAYS="${KEEP_DAYS:-14}"
STAMP="$(date +%Y%m%d-%H%M%S)"

set -a; . "$DEPLOY_DIR/.env"; set +a
mkdir -p "$BACKUP_DIR"

OUT="$BACKUP_DIR/$BANK_DB_NAME-$STAMP.dump"
PGPASSWORD="$BANK_DB_PASSWORD" pg_dump -h 127.0.0.1 -U "$BANK_DB_USER" -Fc "$BANK_DB_NAME" > "$OUT"
echo "$(date -Is) backed up $BANK_DB_NAME -> $OUT ($(du -h "$OUT" | cut -f1))"

# Only this app's own dumps, in case BACKUP_DIR is ever shared with another app.
find "$BACKUP_DIR" -maxdepth 1 -name "$BANK_DB_NAME-*.dump" -mtime +"$KEEP_DAYS" -delete
