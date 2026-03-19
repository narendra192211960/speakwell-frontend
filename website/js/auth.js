const Auth = {
    // Check if user is logged in
    checkLogin: () => {
        const userId = localStorage.getItem('user_id');
        if (!userId && !window.location.pathname.includes('login.html') && 
            !window.location.pathname.includes('signup.html') && 
            !window.location.pathname.includes('index.html')) {
            window.location.href = 'login.html';
        }
        return userId;
    },

    // Global Logout
    logout: () => {
        localStorage.removeItem('user_id');
        localStorage.removeItem('user_name');
        window.location.href = 'login.html';
    },

    // Session helper
    getUserId: () => localStorage.getItem('user_id'),
    getUserName: () => localStorage.getItem('user_name')
};

// Auto-redirect if trying to access home while logged out
Auth.checkLogin();

window.Auth = Auth;
