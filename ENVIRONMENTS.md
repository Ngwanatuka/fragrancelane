# Environment Setup Guide

This project supports three environments: Local, Development, and Production.

## Environment Files

- `.env.local` - Local development environment
- `.env.dev` - Development environment
- `.env.prod` - Production environment

## Spring Profiles

- `application-local.properties` - Local development configuration
- `application-dev.properties` - Development configuration
- `application-prod.properties` - Production configuration

## Docker Compose Files

- `docker-compose.local.yml` - Local development setup
- `docker-compose.dev.yml` - Development environment setup
- `docker-compose.prod.yml` - Production environment setup

## Running Environments

### Local Development

For local development without Docker (using local MySQL):

```bash
# Set environment variables or use .env.local
export SPRING_PROFILES_ACTIVE=local
mvn spring-boot:run
```

For local development with Docker:

```bash
cp .env.local .env
docker-compose -f docker-compose.local.yml up --build
```

### Development Environment

```bash
cp .env.dev .env
docker-compose -f docker-compose.dev.yml up --build
```

### Production Environment

```bash
cp .env.prod .env
docker-compose -f docker-compose.prod.yml up --build
```

## Environment Variables

### Database
- `MYSQL_ROOT_PASSWORD` - MySQL root password
- `MYSQL_DATABASE` - Database name
- `MYSQL_USER` - Database user
- `MYSQL_PASSWORD` - Database password

### Application
- `SPRING_PROFILES_ACTIVE` - Active Spring profile (local/dev/prod)
- `SPRING_DATASOURCE_URL` - Database connection URL
- `SPRING_DATASOURCE_USERNAME` - Database username
- `SPRING_DATASOURCE_PASSWORD` - Database password
- `APP_FRONTEND_URL` - Frontend application URL

### Payments
- `YOCO_SECRET_KEY` - Yoco payment secret key
- `YOCO_PUBLIC_KEY` - Yoco payment public key

### Email
- `MAIL_HOST` - SMTP host
- `MAIL_PORT` - SMTP port
- `MAIL_USERNAME` - SMTP username
- `MAIL_PASSWORD` - SMTP password

### AWS Cognito
- `COGNITO_USER_POOL_ID` - Cognito User Pool ID
- `COGNITO_CLIENT_ID` - Cognito Client ID
- `AWS_REGION` - AWS region

### AWS Backups
- `S3_BUCKET` - S3 bucket name for database backups
- `AWS_ACCESS_KEY_ID` - AWS access key ID for S3 access
- `AWS_SECRET_ACCESS_KEY` - AWS secret access key for S3 access

## Notes

- Local environment uses `create-drop` for Hibernate DDL to recreate schema on each run
- Dev and Prod environments use `validate` to ensure schema matches migrations
- Local environment exposes ports directly for easy development
- Dev and Prod environments use Nginx as reverse proxy
- Update the `.env` files with your actual credentials and keys
- For production, ensure SSL certificates are properly configured