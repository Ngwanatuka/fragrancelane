# Application Maintenance Guide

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
