const API_BASE_URL = 'http://localhost:8080/api';

const authHeader = () => {
    const user = JSON.parse(localStorage.getItem('user'));
    if (user && user.token) {
        return { 'Authorization': 'Bearer ' + user.token, 'Content-Type': 'application/json' };
    } else {
        return { 'Content-Type': 'application/json' };
    }
};

const getCurrentUser = () => {
    return JSON.parse(localStorage.getItem('user'));
};

const logout = () => {
    localStorage.removeItem('user');
    window.location.href = '/login.html';
};

// Simple notification
const showToast = (message) => {
    // Implementation would use Bootstrap toast or simple alert for now
    alert(message);
};
