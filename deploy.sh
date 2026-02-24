#!/bin/bash
set -e

SERVER_IP="52.207.224.164"
SSH_USER="ubuntu"
KEY_PATH="perfume-key.pem"

echo "--> Packaging application..."
tar -czf deploy_package.tar.gz --exclude='aws' --exclude='.git' --exclude='target' --exclude='node_modules' --exclude='.idea' --exclude='*.tar.gz' --exclude='awscliv2.zip' --exclude='./data' .

echo "--> Cleaning up remote server disk space before upload..."
ssh -o StrictHostKeyChecking=no -i $KEY_PATH $SSH_USER@$SERVER_IP "sudo docker system prune -af --volumes || true"

echo "--> Uploading files to $SERVER_IP..."
scp -o StrictHostKeyChecking=no -i $KEY_PATH deploy_package.tar.gz .env setup_server.sh $SSH_USER@$SERVER_IP:~/

echo "--> Connecting to server to run setup and deploy..."
ssh -o StrictHostKeyChecking=no -i $KEY_PATH $SSH_USER@$SERVER_IP << 'EOF'
    set -e
    
    # Check if Docker is installed
    if ! command -v docker &> /dev/null; then
        echo "Docker not found. Running setup script..."
        chmod +x setup_server.sh
        # Run setup script non-interactively
        # Assuming passwordless sudo on EC2
        ./setup_server.sh
    else
        echo "Docker is already installed."
    fi

    # Prepare application directory
    mkdir -p app
    
    # Clean up potential leftovers from previous deployments
    rm -rf app/aws app/node_modules app/target app/src
    
    # Extract package
    echo "Extracting application..."
    tar -xzf deploy_package.tar.gz -C app
    rm deploy_package.tar.gz
    
    # Move .env to app directory
    mv .env app/
    
    # Go to app directory
    cd app
    
    # Backup database before stopping
    echo "Creating safety backup of database..."
    mkdir -p database_backups
    TIMESTAMP=$(date +%Y%m%d_%H%M%S)
    # Check if container exists and is running
    if sudo docker ps -q -f name=perfume_db > /dev/null; then
        sudo docker exec perfume_db mysqldump -u perfume_user -pperfume_password perfume_db > "database_backups/backup_$TIMESTAMP.sql" || echo "Warning: Database backup failed"
        echo "Database backup saved to app/database_backups/backup_$TIMESTAMP.sql"
    else
        echo "Database container not running, skipping backup."
    fi

    # Stop existing containers
    echo "Stopping existing containers..."
    sudo docker compose down || sudo docker-compose down || true
    
    # Force remove known containers to prevent conflicts
    sudo docker rm -f perfume_db perfume_app || true
    
    # Start new containers
    echo "Starting application..."
    sudo docker image prune -f
    sudo docker compose up -d --build
    
    echo "Deployment tasks on server completed."
EOF

echo "--> Deployment script finished successfully!"
echo "Visit http://$SERVER_IP or https://fragrancelane.online (if DNS is propagated) to check."
