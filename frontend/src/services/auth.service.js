import api from './api';

const AuthService = {
    login: async (credentials) => {
        const response = await api.post('/auth/login', {
            username: credentials.username || credentials.email, // backend expects username but frontend form uses email as username often
            password: credentials.password
        });
        
        const userData = response.data;
        if (userData.accessToken) {
            const storage = credentials.rememberMe ? localStorage : sessionStorage;
            storage.setItem('user', JSON.stringify(userData));
        }
        return userData;
    },

    register: async (userData) => {
        // Map form fields to backend expected fields if necessary
        return await api.post('/auth/register', userData);
    },

    logout: () => {
        localStorage.removeItem('user');
        sessionStorage.removeItem('user');
    },

    getCurrentUser: () => {
        return JSON.parse(localStorage.getItem('user')) || JSON.parse(sessionStorage.getItem('user'));
    },
    
    getToken: () => {
        const user = AuthService.getCurrentUser();
        return user?.accessToken;
    }
};

export default AuthService;
