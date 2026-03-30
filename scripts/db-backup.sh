#!/bin/sh
set -e

# Script for local DB backups (dockerized cron loop).
# Requires DB container reachable as host 'db' from compose network.

BACKUP_DIR="/backups"
mkdir -p "$BACKUP_DIR"

TIMESTAMP=$(date +"%Y%m%d_%H%M%S")
BACKUP_FILE="$BACKUP_DIR/backup_$TIMESTAMP.sql"

# Credentials should be in environment, fallback to defaults from compose.
DB_USER=${DB_USER:-perfume_user}
DB_PASSWORD=${DB_PASSWORD:-perfume_password}
DB_NAME=${DB_NAME:-perfume_db}
DB_HOST=${DB_HOST:-db}
DB_PORT=${DB_PORT:-3306}

echo "[db-backup] Creating backup $BACKUP_FILE"

mysqldump --no-tablespaces -h "$DB_HOST" -P "$DB_PORT" -u "$DB_USER" -p"$DB_PASSWORD" "$DB_NAME" > "$BACKUP_FILE" \
  && echo "[db-backup] Backup created successfully" \
  || (echo "[db-backup] mysqldump failed" && exit 1)

# Retain 30 most recent backups locally.
find "$BACKUP_DIR" -maxdepth 1 -name 'backup_*.sql' -type f -printf '%T@ %p\n' \
  | sort -n -r \
  | awk 'NR>30 {print $2}' \
  | xargs -r rm -f

echo "[db-backup] Retention applied (keep latest 30)."
