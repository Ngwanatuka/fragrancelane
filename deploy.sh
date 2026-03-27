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
        sudo docker system prune -af --volumes && \
        sudo docker builder prune -af && \
        rm -rf ~/perfume-ecommerce/.git || true
    fi
"

echo "--> Uploading files to $SERVER_IP..."
scp -o StrictHostKeyChecking=no -i $KEY_PATH deploy_package.tar.gz .env.$ENV setup_server.sh $SSH_USER@$SERVER_IP:~/

echo "--> Connecting to server to run setup and deploy for $ENV environment..."
ssh -o StrictHostKeyChecking=no -i $KEY_PATH $SSH_USER@$SERVER_IP << EOF
    set -e
    
    # Set environment variable
    ENV="$ENV"
    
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
    mv .env.\$ENV app/.env
    
    # Set compose file based on environment
    if [ "\$ENV" = "prod" ]; then
        COMPOSE_FILE="docker-compose.prod.yml"
    else
        COMPOSE_FILE="docker-compose.yml"
    fi
    echo "Using compose file: \$COMPOSE_FILE"
    
    # Backup database before starting new deployment
    echo "Creating safety backup of database..."
    mkdir -p database_backups
    TIMESTAMP=$(date +%Y%m%d_%H%M%S)
    # Try to find the database container (service 'db' in project 'app' or current directory)
    DB_CONTAINER=$(sudo docker ps -q -f name=db -f status=running | head -n 1)
    BACKUP_FILE="database_backups/backup_$TIMESTAMP.sql"
    if [ -n "$DB_CONTAINER" ]; then
        echo "Creating backup from container: $DB_CONTAINER"
        sudo docker exec $DB_CONTAINER mysqldump -u perfume_user -pperfume_password perfume_db > "$BACKUP_FILE" || echo "Warning: Database backup failed"
        echo "Database backup saved to $BACKUP_FILE"
    else
        echo "Database container not running or not found, starting services first..."
        sudo docker compose -f \$COMPOSE_FILE up -d db
        sleep 5
        DB_CONTAINER=$(sudo docker ps -q -f name=db -f status=running | head -n 1)
        if [ -n "$DB_CONTAINER" ]; then
             sudo docker exec $DB_CONTAINER mysqldump -u perfume_user -pperfume_password perfume_db > "database_backups/backup_$TIMESTAMP.sql" || echo "Warning: Database backup failed"
        fi
    fi

    # Apply retention on safety backups (keep 30 most recent)
    find database_backups -maxdepth 1 -name 'backup_*.sql' -type f -printf '%T@ %p\n' \
      | sort -n -r \
      | awk 'NR>30 {print $2}' \
      | xargs -r rm -f

    # Clean up old images to free space
    sudo docker image prune -f

    # Blue-Green zero-downtime deployment
    # Since the app no longer binds to a host port, two containers can run simultaneously.
    echo "Determining current active container..."
    OLD_CONTAINERS=$(sudo docker ps -q -f name=app-app -f status=running)
    OLD_COUNT=$(echo "$OLD_CONTAINERS" | grep -c . || true)

    # Scale to current + 1 to start a new container alongside the old one
    NEW_SCALE=$((OLD_COUNT + 1))
    echo "Starting new container alongside old one (scaling to $NEW_SCALE)..."
    sudo docker compose -f \$COMPOSE_FILE up -d --build --scale app=\$NEW_SCALE --no-recreate app

    # Find the newly created container ID
    sleep 2
    NEW_CONTAINERS=$(sudo docker ps -q -f name=app-app -f status=running)
    if [ -z "$OLD_CONTAINERS" ]; then
        NEW_CONTAINER_ID=$NEW_CONTAINERS
    else
        NEW_CONTAINER_ID=$(comm -13 <(echo "$OLD_CONTAINERS" | sort) <(echo "$NEW_CONTAINERS" | sort) | head -n 1)
    fi

    if [ -z "$NEW_CONTAINER_ID" ]; then
        echo "Falling back to standard restart..."
        sudo docker compose -f \$COMPOSE_FILE up -d --build app
        NEW_CONTAINER_ID=$(sudo docker ps -q -f name=app-app -f status=running | head -n 1)
    fi

    echo "New container ID: $NEW_CONTAINER_ID"

    # Wait for new container to be healthy via its internal Docker IP
    echo "Waiting for new container to become healthy..."
    NEW_CONTAINER_IP=$(sudo docker inspect -f '{{range.NetworkSettings.Networks}}{{.IPAddress}}{{end}}' $NEW_CONTAINER_ID)
    attempt_counter=0
    max_attempts=90
    until curl --output /dev/null --silent --fail "http://$NEW_CONTAINER_IP:8080/actuator/health" || \
          curl --output /dev/null --silent --fail "http://$NEW_CONTAINER_IP:8080/"; do
        if [ ${attempt_counter} -eq ${max_attempts} ]; then
            echo "Max attempts reached. New container failed to start. Rolling back..."
            sudo docker logs $NEW_CONTAINER_ID --tail 100
            sudo docker stop $NEW_CONTAINER_ID && sudo docker rm $NEW_CONTAINER_ID
            exit 1
        fi
        printf '.'
        attempt_counter=$(($attempt_counter+1))
        sleep 3
    done
    echo -e "\nNew container is healthy!"

    # Atomically switch Nginx to point to the new container
    echo "Switching Nginx to new container ($NEW_CONTAINER_IP)..."
    sudo sed -i "s|server .*:8080;|server $NEW_CONTAINER_IP:8080;|g" nginx/conf.d/app.conf
    sudo docker exec app-nginx-1 nginx -s reload

    # Stop and remove old containers
    if [ -n "$OLD_CONTAINERS" ]; then
        for OLD_CONTAINER_ID in $OLD_CONTAINERS; do
            echo "Stopping old container ($OLD_CONTAINER_ID)..."
            sudo docker stop $OLD_CONTAINER_ID
            sudo docker rm $OLD_CONTAINER_ID
        done
    fi

    echo "Deployment tasks on server completed."
EOF

echo "--> Deployment script finished successfully!"
echo "Visit http://$SERVER_IP or https://fragrancelane.online (if DNS is propagated) to check."
