# Application Maintenance Guide

## Database Backups

The application includes automated daily database backups to prevent data loss and tampering.

### Automated Backups

- **Frequency**: Daily at 2:00 AM
- **Storage**: AWS S3 bucket (`${S3_BUCKET}`)
- **Retention**: Last 30 backups (older ones are automatically deleted)
- **Service**: Docker container `backup` runs the backup script

### Manual Backups

During deployment, a backup is created locally in `database_backups/` before applying changes.

To create a manual backup:

```bash
# Connect to the database container
docker exec -it <db_container_id> mysqldump -u perfume_user -p perfume_db > backup.sql

# Upload to S3 (if needed)
aws s3 cp backup.sql s3://your-bucket/backup.sql
```

### Restoring from Backup

To restore from an S3 backup:

```bash
# Download the backup
aws s3 cp s3://your-bucket/backup_YYYYMMDD_HHMMSS.sql backup.sql

# Restore to database
docker exec -i <db_container_id> mysql -u perfume_user -p perfume_db < backup.sql
```

### Monitoring Backups

- Check backup logs: `docker logs <backup_container_id>`
- List S3 backups: `aws s3 ls s3://your-bucket/ --recursive | grep backup_`
- Verify backup integrity: Download and check file size/content

## Disk Space Management

Docker containers and images can consume significant disk space over time. To prevent "no space left on device" errors, perform regular maintenance.

### 1. Prune Unused Docker Artifacts

Run the following command periodically to remove unused containers, networks, and images (both dangling and unreferenced):

```bash
docker system prune -a
```

To remove volumes as well (use with caution as this deletes database data if not backed up):

```bash
docker system prune -a --volumes
```

### 2. Monitor Disk Usage

Check Docker's disk usage:

```bash
docker system df
```

Check system disk usage:

```bash
df -h
```

### 3. Log Management

Docker logs can grow indefinitely. Configure log rotation in `/etc/docker/daemon.json` or individual `docker-compose.yml` services:

```yaml
logging:
  driver: "json-file"
  options:
    max-size: "10m"
    max-file: "3"
```

### 4. Local DB Backup Service

A `db-backup` service is now available in `docker-compose.yml` and `docker-compose.prod.yml`:

- Writes SQL dumps to `./database_backups`
- Runs once per 24 hours (86400 seconds) automatically
- Keeps the 30 most recent backups (older files are removed)

To run the backup service locally:

```bash
docker compose up -d db db-backup
```

To force an immediate backup (and still keep retention):

```bash
docker compose exec db-backup /usr/local/bin/db-backup.sh
```

To inspect backups:

```bash
ls -lh database_backups/
```

### 5. Restore from backup

1. Stop app containers to prevent write conflict (optional for read-only restore test):

```bash
docker compose stop app
```

2. Pick a backup file:

```bash
BACKUP_FILE=$(ls -1t database_backups/backup_*.sql | head -n 1)
```

3. Restore into MySQL container:

```bash
docker compose exec db sh -c "mysql -uperfume_user -pperfume_password perfume_db < /backup.sql" \
  # if file in container, use volume mount
```

Or using host path mounted into container if not inside:

```bash
docker compose exec -T db sh -c "mysql -uperfume_user -pperfume_password perfume_db" < "$BACKUP_FILE"
```

4. Validate key data exists (e.g., user count, product count) by query.

5. Restart app if stopped:

```bash
docker compose up -d app
```

