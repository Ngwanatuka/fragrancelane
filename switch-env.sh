#!/bin/bash

# Environment switcher script
# Usage: ./switch-env.sh [local|dev|prod]

ENV=$1

if [ -z "$ENV" ]; then
    echo "Usage: $0 [local|dev|prod]"
    exit 1
fi

case $ENV in
    local)
        cp .env.local .env
        echo "Switched to local environment"
        ;;
    dev)
        cp .env.dev .env
        echo "Switched to development environment"
        ;;
    prod)
        cp .env.prod .env
        echo "Switched to production environment"
        ;;
    *)
        echo "Invalid environment. Use local, dev, or prod"
        exit 1
        ;;
esac