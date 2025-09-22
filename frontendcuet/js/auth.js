// Authentication utilities for CUET eCash frontend

// Check if user is authenticated
function isAuthenticated() {
    const token = localStorage.getItem('token');
    const userRole = localStorage.getItem('userRole');
    return token && userRole;
}

// Get current user info
function getCurrentUser() {
    return {
        token: localStorage.getItem('token'),
        userName: localStorage.getItem('userName'),
        userRole: localStorage.getItem('userRole'),
        userEmail: localStorage.getItem('userEmail')
    };
}

// Enforce authentication - redirect to login if not authenticated
function enforceAuth(requiredRole = null) {
    const user = getCurrentUser();
    
    if (!user.token) {
        alert('Please login to access this page.');
        window.location.href = 'loginpage.html';
        return false;
    }
    
    if (requiredRole && user.userRole !== requiredRole) {
        alert(`Access denied. This page requires ${requiredRole} role.`);
        window.location.href = 'loginpage.html';
        return false;
    }
    
    return true;
}

// Fetch with authentication headers
async function fetchWithAuth(url, options = {}) {
    const token = localStorage.getItem('token');
    
    if (!token) {
        throw new Error('No authentication token found');
    }
    
    const defaultOptions = {
        headers: {
            'Authorization': `Bearer ${token}`,
            'Content-Type': 'application/json',
            ...options.headers
        }
    };
    
    const finalOptions = {
        ...options,
        headers: {
            ...defaultOptions.headers,
            ...options.headers
        }
    };
    
    const response = await fetch(`http://localhost:8080${url}`, finalOptions);
    
    // If unauthorized, redirect to login
    if (response.status === 401) {
        localStorage.clear();
        alert('Session expired. Please login again.');
        window.location.href = 'loginpage.html';
        throw new Error('Unauthorized');
    }
    
    return response;
}

// Logout function
function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('userName');
    localStorage.removeItem('userRole');
    localStorage.removeItem('userEmail');
    alert('Logged out successfully!');
    window.location.href = 'loginpage.html';
}

// Setup logout buttons
function setupLogoutButtons() {
    document.querySelectorAll('.logout-btn').forEach(btn => {
        btn.addEventListener('click', (e) => {
            e.preventDefault();
            logout();
        });
    });
}

// Initialize auth on page load
document.addEventListener('DOMContentLoaded', () => {
    setupLogoutButtons();
});