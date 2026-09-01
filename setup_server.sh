#!/bin/bash
set -e

# Update and install prereqs
sudo apt-get update
sudo apt-get install -y ca-certificates curl gnupg lsb-release

# Add Docker's official GPG key
sudo mkdir -p /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg

# Set up the repository
echo \
  "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu \
  $(lsb_release -cs) stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

# Install Docker Engine
sudo apt-get update
sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-compose-plugin

# Install standalone docker-compose (optional but good to have)
sudo curl -L "https://github.com/docker/compose/releases/download/v2.24.1/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose

# Add user to docker group
sudo usermod -aG docker $USER

# Configure Docker daemon for log rotation
echo "Configuring Docker daemon log rotation..."
sudo mkdir -p /etc/docker
echo '{
  "log-driver": "json-file",
  "log-opts": {
    "max-size": "10m",
    "max-file": "3"
  }
}' | sudo tee /etc/docker/daemon.json > /dev/null
sudo systemctl restart docker

# Configure systemd journald to use max 100M
echo "Configuring journald size limit..."
sudo sed -i 's/.*SystemMaxUse=.*/SystemMaxUse=100M/' /etc/systemd/journald.conf
if ! grep -q "SystemMaxUse=100M" /etc/systemd/journald.conf; then
    echo "SystemMaxUse=100M" | sudo tee -a /etc/systemd/journald.conf > /dev/null
fi
sudo systemctl restart systemd-journald

# Setup automated weekly cleanup
echo "Setting up weekly cleanup cron job..."
cat << 'EOF' | sudo tee /usr/local/bin/system-cleanup.sh > /dev/null
#!/bin/bash
docker system prune -af --volumes
docker builder prune -af
journalctl --vacuum-time=1d
apt-get clean
EOF
sudo chmod +x /usr/local/bin/system-cleanup.sh
if [ ! -f /etc/cron.weekly/system-cleanup ]; then
    sudo ln -s /usr/local/bin/system-cleanup.sh /etc/cron.weekly/system-cleanup
fi

echo "Docker installation and configuration complete. Please log out and back in."
