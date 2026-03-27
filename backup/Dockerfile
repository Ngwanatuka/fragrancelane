FROM alpine:latest

# Install necessary packages
RUN apk add --no-cache mysql-client aws-cli bash

# Create backup directory
RUN mkdir -p /backup

# Copy backup script and crontab
COPY backup.sh /backup/backup.sh
COPY crontab /etc/crontabs/root

# Make script executable
RUN chmod +x /backup/backup.sh

# Start cron
CMD ["crond", "-f", "-l", "8"]