// Cognito Service Wrapper
// Requires amazon-cognito-identity-js to be loaded (via CDN or bundle)

const CognitoService = {
    poolData: {
        UserPoolId: 'us-east-1_sgKOz12Hh', // Created via setup_cognito.sh
        ClientId: '70vffb3sd66ma7v8m1bnduvoug' // Created via setup_cognito.sh
    },

    getUserPool() {
        if (typeof AmazonCognitoIdentity === 'undefined') {
            console.error('AmazonCognitoIdentity library not loaded');
            return null;
        }
        return new AmazonCognitoIdentity.CognitoUserPool(this.poolData);
    },

    signUp(username, email, password) {
        return new Promise((resolve, reject) => {
            const userPool = this.getUserPool();
            if (!userPool) return reject('Cognito library missing');

            const attributeList = [];
            const dataEmail = {
                Name: 'email',
                Value: email,
            };
            const attributeEmail = new AmazonCognitoIdentity.CognitoUserAttribute(dataEmail);
            attributeList.push(attributeEmail);

            userPool.signUp(username, password, attributeList, null, (err, result) => {
                if (err) {
                    reject(err);
                    return;
                }
                resolve(result.user);
            });
        });
    },

    confirmSignUp(username, code) {
        return new Promise((resolve, reject) => {
            const userPool = this.getUserPool();
            const userData = {
                Username: username,
                Pool: userPool,
            };
            const cognitoUser = new AmazonCognitoIdentity.CognitoUser(userData);

            cognitoUser.confirmRegistration(code, true, (err, result) => {
                if (err) {
                    reject(err);
                    return;
                }
                resolve(result);
            });
        });
    },

    signIn(username, password) {
        return new Promise((resolve, reject) => {
            const userPool = this.getUserPool();
            const authenticationData = {
                Username: username,
                Password: password,
            };
            const authenticationDetails = new AmazonCognitoIdentity.AuthenticationDetails(authenticationData);

            const userData = {
                Username: username,
                Pool: userPool,
            };
            const cognitoUser = new AmazonCognitoIdentity.CognitoUser(userData);

            cognitoUser.authenticateUser(authenticationDetails, {
                onSuccess: async (result) => {
                    const accessToken = result.getAccessToken().getJwtToken();
                    const idToken = result.getIdToken().getJwtToken();
                    const sub = result.getAccessToken().payload.sub;
                    const email = result.getIdToken().payload.email;

                    try {
                        const response = await fetch('/api/user/sync', {
                            method: 'POST',
                            headers: {
                                'Authorization': 'Bearer ' + accessToken,
                                'Content-Type': 'application/json'
                            },
                            body: JSON.stringify({
                                username: username,
                                email: email
                            })
                        });

                        if (response.ok) {
                            const user = await response.json();
                            resolve({
                                username: user.username,
                                token: accessToken,
                                id: user.id, // Real Backend ID (Long)
                                email: user.email,
                                role: user.role
                            });
                        } else {
                            console.error("User sync failed:", response.status);
                            reject(new Error("Failed to synchronize user profile"));
                        }
                    } catch (err) {
                        console.error("User sync error:", err);
                        reject(err);
                    }
                },
                onFailure: (err) => {
                    reject(err);
                },
            });
        });
    },

    async syncUserWithBackend(username, email, sub) {
        try {
            // Need a token to sync? Usually we sync *after* login
            // But we need to use a public endpoint or use the token we just got.
            // Let's assume we use the token we just got.
            // But wait, the return from signIn uses the promise.
            // We can do this in the app code after login success.
            // But doing it here is cleaner if we can.
            // Actually, best to let the app handle the "User" state.
        } catch (e) {
            console.error("Failed to sync user", e);
        }
    },

    forgotPassword(username) {
        return new Promise((resolve, reject) => {
            const userPool = this.getUserPool();
            const userData = {
                Username: username,
                Pool: userPool,
            };
            const cognitoUser = new AmazonCognitoIdentity.CognitoUser(userData);

            cognitoUser.forgotPassword({
                onSuccess: function (data) {
                    // successfully initiated reset procedure of user
                    resolve(data);
                },
                onFailure: function (err) {
                    reject(err);
                },
                //Optional automatic callback
                inputVerificationCode: function (data) {
                    // This is usually redundant if we resolve on success, 
                    // since we'll redirect to a new page for code entry.
                    resolve({ status: 'CODE_SENT', destination: data });
                }
            });
        });
    },

    confirmPassword(username, verificationCode, newPassword) {
        return new Promise((resolve, reject) => {
            const userPool = this.getUserPool();
            const userData = {
                Username: username,
                Pool: userPool,
            };
            const cognitoUser = new AmazonCognitoIdentity.CognitoUser(userData);

            cognitoUser.confirmPassword(verificationCode, newPassword, {
                onSuccess: function () {
                    resolve();
                },
                onFailure: function (err) {
                    reject(err);
                }
            });
        });
    }
};
