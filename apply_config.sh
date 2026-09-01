#!/bin/bash
echo 'Configuring Docker daemon log rotation...'
sudo mkdir -p /etc/docker
cat << 'EOF' | sudo tee /etc/docker/daemon.json > /dev/null
{
  "log-driver": "json-file",
  "log-opts": {
    "max-size": "10m",
    "max-file": "3"
  }
}
EOF
sudo systemctl restart docker

echo 'Configuring journald size limit...'
sudo sed -i 's/.*SystemMaxUse=.*/SystemMaxUse=100M/' /etc/systemd/journald.conf
if ! grep -q 'SystemMaxUse=100M' /etc/systemd/journald.conf; then
    echo 'SystemMaxUse=100M' | sudo tee -a /etc/systemd/journald.conf > /dev/null
fi
sudo systemctl restart systemd-journald

echo 'Setting up weekly cleanup cron job...'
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

echo "Done"
