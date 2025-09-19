// Authentication utilities for JWT handling
const API_BASE_URL = 'http://localhost:8081/api';

// Token management
function getToken() {
    return localStorage.getItem('jwt_token');
}

function setToken(token) {
    localStorage.setItem('jwt_token', token);
}

function removeToken() {
    localStorage.removeItem('jwt_token');
    localStorage.removeItem('user_info');
}

function getUserInfo() {
    const userInfo = localStorage.getItem('user_info');
    return userInfo ? JSON.parse(userInfo) : null;
}

function setUserInfo(userInfo) {
    localStorage.setItem('user_info', JSON.stringify(userInfo));
}

function isAuthenticated() {
    const token = getToken();
    if (!token) return false;
    
    try {
        const payload = JSON.parse(atob(token.split('.')[1]));
        const currentTime = Date.now() / 1000;
        return payload.exp > currentTime;
    } catch (error) {
        return false;
    }
}

// API request helper with JWT
async function apiRequest(url, options = {}) {
    const token = getToken();
    const defaultHeaders = {
        'Content-Type': 'application/json',
        ...(token && { 'Authorization': `Bearer ${token}` })
    };
    
    const config = {
        headers: {
            ...defaultHeaders,
            ...options.headers
        },
        ...options
    };
    
    console.log(`🔄 API Request: ${options.method || 'GET'} ${API_BASE_URL}${url}`);
    console.log('📦 Request config:', config);
    
    try {
        // Check if backend is accessible
        const response = await fetch(`${API_BASE_URL}${url}`, config);
        console.log(`📡 Response status: ${response.status} ${response.statusText}`);
        
        // Handle different response types
        let data;
        const contentType = response.headers.get('content-type');
        
        if (contentType && contentType.includes('application/json')) {
            data = await response.json();
        } else {
            data = await response.text();
        }
        
        console.log('📄 Response data:', data);
        
        if (!response.ok) {
            // Handle different error formats
            let errorMessage;
            
            if (response.status === 401) {
                errorMessage = 'Authentication failed. Please check your credentials.';
            } else if (response.status === 403) {
                errorMessage = 'Access denied. You don\'t have permission to access this resource.';
            } else if (response.status === 404) {
                errorMessage = 'Endpoint not found. Please check the URL.';
            } else if (response.status >= 500) {
                errorMessage = 'Server error. Please try again later.';
            } else {
                errorMessage = typeof data === 'object' ? 
                    (data.message || data.error || `HTTP error! status: ${response.status}`) : 
                    data || `HTTP error! status: ${response.status}`;
            }
            
            throw new Error(errorMessage);
        }
        
        return { success: true, data };
    } catch (error) {
        console.error('❌ API request failed:', error);
        
        // Handle network errors
        if (error.name === 'TypeError' && error.message.includes('fetch')) {
            return { 
                success: false, 
                message: '🚫 Cannot connect to backend. Please ensure the server is running on http://localhost:8081'
            };
        }
        
        return { success: false, message: error.message };
    }
}

// Authentication functions
async function login(email, password) {
    console.log('Attempting login for email:', email);
    
    // Validate input
    if (!validateEmail(email)) {
        return { success: false, message: 'Please enter a valid email address.' };
    }
    
    if (!validatePassword(password)) {
        return { success: false, message: 'Password must be at least 6 characters long.' };
    }
    
    const response = await apiRequest('/auth/signin', {
        method: 'POST',
        body: JSON.stringify({ email, password })
    });
    
    if (response.success) {
        console.log('Login successful:', response.data);
        const { token, name, email: userEmail, role } = response.data;
        setToken(token);
        setUserInfo({ name, email: userEmail, role });
        console.log('User info stored:', { name, email: userEmail, role });
    } else {
        console.error('Login failed:', response.message);
    }
    
    return response;
}

async function signup(name, email, password, role = 'USER') {
    console.log('Attempting signup for email:', email);
    
    // Validate input
    if (!name || name.trim().length < 2) {
        return { success: false, message: 'Name must be at least 2 characters long.' };
    }
    
    if (!validateEmail(email)) {
        return { success: false, message: 'Please enter a valid email address.' };
    }
    
    if (!validatePassword(password)) {
        return { success: false, message: 'Password must be at least 6 characters long.' };
    }
    
    const response = await apiRequest('/auth/signup', {
        method: 'POST',
        body: JSON.stringify({ name, email, password, role })
    });
    
    if (response.success) {
        console.log('Signup successful:', response.data);
    } else {
        console.error('Signup failed:', response.message);
    }
    
    return response;
}

function logout() {
    removeToken();
    window.location.href = 'login.html';
}

// Protected data loading
async function loadProtectedData() {
    return await apiRequest('/logins', {
        method: 'GET'
    });
}

// Message display utility
function showMessage(message, type = 'info') {
    const messageElement = document.getElementById('message');
    if (messageElement) {
        messageElement.textContent = message;
        messageElement.className = `message ${type}`;
        messageElement.style.display = 'block';
        
        // Auto-hide success messages
        if (type === 'success') {
            setTimeout(() => {
                messageElement.style.display = 'none';
            }, 5000);
        }
    }
}

// Form validation helpers
function validateEmail(email) {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailRegex.test(email);
}

function validatePassword(password) {
    return password.length >= 6;
}

// Auto-redirect if not authenticated (for protected pages)
function requireAuth() {
    if (!isAuthenticated()) {
        window.location.href = 'login.html';
        return false;
    }
    return true;
}

// Auto-redirect if already authenticated (for auth pages)
function redirectIfAuthenticated() {
    if (isAuthenticated()) {
        window.location.href = 'dashboard.html';
        return true;
    }
    return false;
}

// Token refresh utility (for future implementation)
async function refreshToken() {
    // This would typically call a refresh endpoint
    // For now, just check if current token is valid
    return isAuthenticated();
}

// Error handling for expired tokens
function handleTokenExpiry() {
    removeToken();
    showMessage('Your session has expired. Please log in again.', 'error');
    setTimeout(() => {
        window.location.href = 'login.html';
    }, 2000);
}

// Check token expiry periodically
function startTokenExpiryCheck() {
    setInterval(() => {
        if (getToken() && !isAuthenticated()) {
            handleTokenExpiry();
        }
    }, 60000); // Check every minute
}

// Initialize token expiry checking on authenticated pages
if (window.location.pathname.includes('dashboard')) {
    startTokenExpiryCheck();
}

// Global error handler for API calls
window.addEventListener('unhandledrejection', function(event) {
    console.error('Unhandled promise rejection:', event.reason);
    if (event.reason.message && event.reason.message.includes('401')) {
        handleTokenExpiry();
    }
});

// Utility function to format dates
function formatDate(dateString) {
    return new Date(dateString).toLocaleDateString('en-US', {
        year: 'numeric',
        month: 'long',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    });
}

// Export functions for use in other scripts
window.authUtils = {
    login,
    signup,
    logout,
    isAuthenticated,
    getUserInfo,
    loadProtectedData,
    showMessage,
    validateEmail,
    validatePassword,
    requireAuth,
    redirectIfAuthenticated,
    getToken,
    formatDate
};