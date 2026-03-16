#!/bin/bash
set -e

SERVER_IP="184.72.76.127"
SSH_USER="ubuntu"
KEY_PATH="perfume-key.pem"

echo "--> Building application locally..."
mvn clean package -Dmaven.test.skip=true

echo "--> Packaging application..."
tar -czf deploy_package.tar.gz --exclude='.git' --exclude='node_modules' --exclude='.idea' --exclude='*.tar.gz' --exclude='./data' --exclude='src' Dockerfile docker-compose.yml .dockerignore nginx target/*.jar

echo "--> Cleaning up remote server disk space before upload..."
ssh -o StrictHostKeyChecking=no -i $KEY_PATH $SSH_USER@$SERVER_IP "sudo docker system prune -af --volumes && sudo docker builder prune -af || true"

echo "--> Uploading files to $SERVER_IP..."
scp -o StrictHostKeyChecking=no -i $KEY_PATH deploy_package.tar.gz .env setup_server.sh $SSH_USER@$SERVER_IP:~/

echo "--> Connecting to server to run setup and deploy..."
ssh -o StrictHostKeyChecking=no -i $KEY_PATH $SSH_USER@$SERVER_IP << 'EOF'
    set -e
    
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
    mv .env app/
    
    # Go to app directory
    cd app
    
    # Backup database before starting new deployment
    echo "Creating safety backup of database..."
    mkdir -p database_backups
    TIMESTAMP=$(date +%Y%m%d_%H%M%S)
    if sudo docker ps -q -f name=perfume_db > /dev/null; then
        sudo docker exec perfume_db mysqldump -u perfume_user -pperfume_password perfume_db > "database_backups/backup_$TIMESTAMP.sql" || echo "Warning: Database backup failed"
        echo "Database backup saved to app/database_backups/backup_$TIMESTAMP.sql"
    else
        echo "Database container not running, skipping backup."
    fi

    # Clean up old images to free space
    sudo docker image prune -f

    # Determine currently running container
    echo "Determining current active container..."
    OLD_CONTAINERS=$(sudo docker ps -q -f name=app-app -f status=running)
    OLD_COUNT=$(echo "$OLD_CONTAINERS" | grep -c . || true)
    
    # Scale to current + 1 to force a new container to be created
    NEW_SCALE=$((OLD_COUNT + 1))
    
    echo "Starting new container (scaling to $NEW_SCALE)..."
    sudo docker compose up -d --build --scale app=$NEW_SCALE --no-recreate app

    # Find the newly created container
    NEW_CONTAINERS=$(sudo docker ps -q -f name=app-app -f status=running)
    
    if [ -z "$OLD_CONTAINERS" ]; then
        NEW_CONTAINER_ID=$NEW_CONTAINERS
    else
        NEW_CONTAINER_ID=$(echo "$NEW_CONTAINERS" | grep -vF "$OLD_CONTAINERS" | head -n 1 || true)
    fi

    if [ -z "$NEW_CONTAINER_ID" ]; then
        if [ -z "$OLD_CONTAINER_ID" ]; then
             echo "No containers were running. Starting app..."
             sudo docker compose up -d --build app
             NEW_CONTAINER_ID=$(sudo docker ps -q -f name=app-app -f status=running)
        else
             echo "Error: Failed to start new container"
             exit 1
        fi
    fi
    
    echo "New container ID: $NEW_CONTAINER_ID"

    # Wait for the new container to become healthy (status 200)
    echo "Waiting for new container to become healthy..."
    # The container port is dynamically mapped. Let's find its internal IP on the network
    NEW_CONTAINER_IP=$(sudo docker inspect -f '{{range.NetworkSettings.Networks}}{{.IPAddress}}{{end}}' $NEW_CONTAINER_ID)
    
    attempt_counter=0
    max_attempts=60
    until curl --output /dev/null --silent --fail http://$NEW_CONTAINER_IP:8080/actuator/health || curl --output /dev/null --silent --fail http://$NEW_CONTAINER_IP:8080/; do
        if [ ${attempt_counter} -eq ${max_attempts} ];then
          echo "Max attempts reached. Container failed to start properly."
          sudo docker logs $NEW_CONTAINER_ID --tail 50
          sudo docker stop $NEW_CONTAINER_ID
          sudo docker rm $NEW_CONTAINER_ID
          exit 1
        fi
        printf '.'
        attempt_counter=$(($attempt_counter+1))
        sleep 2
    done
    echo -e "\nNew container is healthy!"

    # Update Nginx upstream configuration dynamically
    echo "Updating Nginx configuration to point to new container..."
    sudo docker exec app-nginx-1 rm -f /etc/nginx/conf.d/upstream.conf
    sudo sed -i "s/server .*:8080;/server $NEW_CONTAINER_IP:8080;/" nginx/conf.d/app.conf

    echo "Reloading Nginx..."
    sudo docker exec app-nginx-1 nginx -s reload

    # Stop and remove the old container(s)
    if [ -n "$OLD_CONTAINERS" ]; then
        for OLD_CONTAINER_ID in $OLD_CONTAINERS; do
            if [ "$OLD_CONTAINER_ID" != "$NEW_CONTAINER_ID" ]; then
                echo "Stopping old container ($OLD_CONTAINER_ID)..."
                sudo docker stop $OLD_CONTAINER_ID
                sudo docker rm $OLD_CONTAINER_ID
            fi
        done
    fi

    # Scale back to 1 to update compose file state
    # This prevents docker-compose from thinking it needs 2 containers next time
    # Actually, running scale app=1 might kill the new one if we are not careful.
    # Better to leave it managed manually, or clean up orphaned containers later.
    echo "Deployment tasks on server completed."
EOF

echo "--> Deployment script finished successfully!"
echo "Visit http://$SERVER_IP or https://fragrancelane.online (if DNS is propagated) to check."
