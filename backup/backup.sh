#!/bin/sh

# Database backup script
# This script creates a MySQL dump and uploads it to S3, keeping only the last 30 backups

set -e

# Environment variables (set in docker-compose)
MYSQL_HOST=${MYSQL_HOST:-db}
MYSQL_USER=${MYSQL_USER}
MYSQL_PASSWORD=${MYSQL_PASSWORD}
MYSQL_DATABASE=${MYSQL_DATABASE}
S3_BUCKET=${S3_BUCKET}
AWS_REGION=${AWS_REGION:-us-east-1}

# Timestamp for backup file
TIMESTAMP=$(date +"%Y%m%d_%H%M%S")
BACKUP_FILE="backup_${TIMESTAMP}.sql"
BACKUP_PATH="/tmp/${BACKUP_FILE}"

echo "Starting database backup at $(date)"

# Create mysqldump
mysqldump -h "$MYSQL_HOST" -u "$MYSQL_USER" -p"$MYSQL_PASSWORD" "$MYSQL_DATABASE" > "$BACKUP_PATH"

echo "Dump created: $BACKUP_FILE"

# Upload to S3
aws s3 cp "$BACKUP_PATH" "s3://$S3_BUCKET/$BACKUP_FILE" --region "$AWS_REGION"

echo "Uploaded to S3: s3://$S3_BUCKET/$BACKUP_FILE"

# Clean up old backups (keep last 30)
echo "Cleaning up old backups..."
aws s3api list-objects-v2 --bucket "$S3_BUCKET" --prefix "backup_" --query 'sort_by(Contents, &LastModified)[:-30].Key' --output text | while read -r key; do
    if [ -n "$key" ]; then
        aws s3 rm "s3://$S3_BUCKET/$key"
        echo "Deleted old backup: $key"
    fi
done

# Clean up local temp file
rm -f "$BACKUP_PATH"

echo "Backup completed successfully at $(date)"