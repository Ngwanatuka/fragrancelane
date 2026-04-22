#!/bin/bash
set -e

# Environment parameter (default: prod)
ENV=${1:-prod}

SERVER_IP="184.72.76.127"
SSH_USER="ubuntu"
KEY_PATH="perfume-key.pem"

echo "--> Building application locally..."
mvn clean package -Dmaven.test.skip=true

echo "--> Packaging application for $ENV environment..."
tar -czf deploy_package.tar.gz --exclude='.git' --exclude='node_modules' --exclude='.idea' --exclude='*.tar.gz' --exclude='./data' --exclude='src' Dockerfile docker-compose.yml docker-compose.prod.yml .dockerignore nginx target/*.jar

echo "--> Cleaning up remote server disk space before upload..."
ssh -o StrictHostKeyChecking=no -i $KEY_PATH $SSH_USER@$SERVER_IP " \
    # Check current space
    FREE_SPACE=\$(df -m / | awk 'NR==2 {print \$4}')
    echo \"Current free space: \${FREE_SPACE}MB\"
    
    # Aggressive cleanup if space is low (< 2GB)
    if [ \"\$FREE_SPACE\" -lt 2048 ]; then
        echo \"Low disk space detected. Running deep cleanup...\"
        sudo journalctl --vacuum-time=1d && \
        sudo rm -rf /var/lib/snapd/cache/* && \
        sudo apt-get clean && \
        sudo docker system prune -af && \
        sudo docker builder prune -af && \
        rm -rf ~/perfume-ecommerce/.git || true
    fi
"

echo "--> Uploading files to $SERVER_IP..."
scp -o StrictHostKeyChecking=no -i $KEY_PATH deploy_package.tar.gz .env.$ENV setup_server.sh $SSH_USER@$SERVER_IP:~/

echo "--> Connecting to server to run setup and deploy for $ENV environment..."
ssh -o StrictHostKeyChecking=no -i $KEY_PATH $SSH_USER@$SERVER_IP ENV=$ENV bash -s << 'EOF'
    set -e
    
    # Environment variable is passed in via SSH command
    
    # Check if Docker is installed
    if ! command -v docker &> /dev/null; then
        echo "Docker not found. Running setup script..."
        chmod +x setup_server.sh
        ./setup_server.sh
    else
        echo "Docker is already installed."
    fi

    # Prepare application directory
    mkdir -p app
    
    # Clean up potential leftovers from previous deployments
    rm -rf app/src app/target app/Dockerfile app/docker-compose.yml app/.dockerignore
    
    # Extract package
    echo "Extracting application..."
    tar -xzf deploy_package.tar.gz -C app
    rm deploy_package.tar.gz
    
    # Move .env to app directory
    mv .env.$ENV app/.env

    # Change to application directory
    cd app
    
    # Set compose file based on environment
    if [ "$ENV" = "prod" ]; then
        COMPOSE_FILE="docker-compose.prod.yml"
    else
        COMPOSE_FILE="docker-compose.yml"
    fi
    echo "Using compose file: $COMPOSE_FILE"
    
    # Ensure DB is running and healthy before anything else
    echo "Ensuring database is running..."
    sudo docker compose -f $COMPOSE_FILE up -d db
    echo "Waiting for database to be healthy..."
    db_attempts=0
    until sudo docker compose -f $COMPOSE_FILE ps db | grep -q "healthy"; do
        if [ $db_attempts -eq 30 ]; then
            echo "Database failed to become healthy. Aborting."
            sudo docker compose -f $COMPOSE_FILE logs --tail=30 db
            exit 1
        fi
        printf '.'
        db_attempts=$((db_attempts+1))
        sleep 5
    done
    echo -e "\nDatabase is healthy!"

    # Backup database
    echo "Creating safety backup of database..."
    mkdir -p database_backups
    TIMESTAMP=$(date +%Y%m%d_%H%M%S)
    DB_CONTAINER=$(sudo docker ps -q -f name=app-db -f status=running | head -n 1)
    if [ -n "$DB_CONTAINER" ]; then
        sudo docker exec $DB_CONTAINER mysqldump --no-tablespaces -u perfume_user -pperfume_password perfume_db > "database_backups/backup_$TIMESTAMP.sql" || echo "Warning: Database backup failed"
        echo "Database backup saved to database_backups/backup_$TIMESTAMP.sql"
    fi

    # Apply retention on safety backups (keep 30 most recent)
    find database_backups -maxdepth 1 -name 'backup_*.sql' -type f -printf '%T@ %p\n' \
      | sort -n -r \
      | awk 'NR>30 {print $2}' \
      | xargs -r rm -f

    # Clean up old images to free space
    sudo docker image prune -f

    # Zero-downtime deployment
    echo "Starting zero-downtime deployment..."

    # Kill any extra containers from previous failed deploys (keep only 1 old)
    RUNNING=$(sudo docker ps -q -f name=app-app -f status=running)
    RUNNING_COUNT=$(echo "$RUNNING" | grep -c . || true)
    if [ "$RUNNING_COUNT" -gt 1 ]; then
        echo "Cleaning up $((RUNNING_COUNT - 1)) extra containers from previous deploys..."
        echo "$RUNNING" | tail -n +2 | xargs -r sudo docker stop | xargs -r sudo docker rm
    fi
    OLD_CONTAINER=$(sudo docker ps -q -f name=app-app -f status=running | head -n 1)

    # Build new image and start new container alongside old one
    echo "Building new image..."
    sudo docker compose -f $COMPOSE_FILE build app
    sudo docker compose -f $COMPOSE_FILE up -d --scale app=2 --no-recreate app

    # Identify the new container
    sleep 2
    NEW_CONTAINER=$(sudo docker ps -q -f name=app-app -f status=running | grep -v "$OLD_CONTAINER" | head -n 1)
    if [ -z "$NEW_CONTAINER" ]; then
        NEW_CONTAINER=$(sudo docker ps -q -f name=app-app -f status=running | head -n 1)
    fi
    echo "New container: $NEW_CONTAINER"

    # Wait for new container Docker healthcheck to pass
    echo "Waiting for new container to be healthy..."
    attempt_counter=0
    max_attempts=40
    until sudo docker inspect --format='{{.State.Health.Status}}' $NEW_CONTAINER 2>/dev/null | grep -q 'healthy'; do
        if [ $attempt_counter -eq $max_attempts ]; then
            echo "New container failed to become healthy. Rolling back..."
            sudo docker logs $NEW_CONTAINER --tail 50
            sudo docker stop $NEW_CONTAINER && sudo docker rm $NEW_CONTAINER
            exit 1
        fi
        printf '.'
        attempt_counter=$((attempt_counter+1))
        sleep 5
    done
    echo -e "\nNew container is healthy!"

    # Stop old container (Nginx DNS now routes only to new container)
    if [ -n "$OLD_CONTAINER" ] && [ "$OLD_CONTAINER" != "$NEW_CONTAINER" ]; then
        echo "Stopping old container ($OLD_CONTAINER)..."
        sudo docker stop $OLD_CONTAINER && sudo docker rm $OLD_CONTAINER
    fi

    # Reload Nginx
    NGINX_CONTAINER=$(sudo docker ps -q -f name=nginx -f status=running | head -n 1)
    if [ -n "$NGINX_CONTAINER" ]; then
        sudo docker exec $NGINX_CONTAINER nginx -t && sudo docker exec $NGINX_CONTAINER nginx -s reload
        echo "Nginx reloaded successfully."
    else
        sudo docker compose -f $COMPOSE_FILE restart nginx
    fi

    echo "Deployment tasks on server completed."
EOF

echo "--> Deployment script finished successfully!"
echo "Visit http://$SERVER_IP or https://fragrancelane.online (if DNS is propagated) to check."
