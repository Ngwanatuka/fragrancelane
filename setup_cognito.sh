#!/bin/bash

# Exit on error
set -e

echo "Creating Cognito User Pool..."
POOL_ID=$(aws cognito-idp create-user-pool --pool-name "PerfumeEcommercePool" --auto-verified-attributes email --query "UserPool.Id" --output text)
echo "User Pool Created: $POOL_ID"

echo "Creating App Client..."
# Generate Client (No Secret for browser-based apps)
CLIENT_ID=$(aws cognito-idp create-user-pool-client --user-pool-id $POOL_ID --client-name "PerfumeEcommerceClient" --no-generate-secret --explicit-auth-flows "ALLOW_USER_SRP_AUTH" "ALLOW_REFRESH_TOKEN_AUTH" "ALLOW_CUSTOM_AUTH" --query "UserPoolClient.ClientId" --output text)
echo "App Client Created: $CLIENT_ID"

REGION=$(aws configure get region)
echo "Detected Region: $REGION"

echo ""
echo "---------------------------------------------------"
echo "Add these to your application.properties or .env:"
echo "---------------------------------------------------"
echo "COGNITO_USER_POOL_ID=$POOL_ID"
echo "COGNITO_CLIENT_ID=$CLIENT_ID"
echo "AWS_REGION=$REGION"
echo "---------------------------------------------------"
echo ""

echo "Updating application.properties automatically..."
# Simple replacement if placeholders exist, or append
# Ideally we just output it for the user to verify, but let's try to sed it if we can find the placeholders
# For now, just outputting is safer.
