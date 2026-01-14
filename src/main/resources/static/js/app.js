const API_BASE_URL = 'http://localhost:8080/api';

const authHeader = (multipart = false) => {
    const user = JSON.parse(localStorage.getItem('user'));
    if (user && user.token) {
        // For multipart/form-data, don't set Content-Type - let browser set it with boundary
        if (multipart) {
            return { 'Authorization': 'Bearer ' + user.token };
        }
        return { 'Authorization': 'Bearer ' + user.token, 'Content-Type': 'application/json' };
    } else {
        // For multipart/form-data, don't set Content-Type
        if (multipart) {
            return {};
        }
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
