
import axios from 'axios';

const axiosClient = axios.create({
    baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api',
    headers: {
        'Content-Type': 'application/json',
    },
    withCredentials: true,
});

axiosClient.interceptors.request.use((config) => {
    const stored = localStorage.getItem('plantryUser');
    if (stored) {
        try {
            const parsed = JSON.parse(stored);
            if (parsed.expiresAt && Date.now() > parsed.expiresAt) {
                
                localStorage.removeItem('plantryUser');
                window.location.href = '/login';
                return Promise.reject(new Error('Session expired'));
            }
            if (parsed.token) {
                config.headers.Authorization = `Bearer ${parsed.token}`;
            }
        } catch { localStorage.removeItem('plantryUser');
        }
    }
    return config;
});


axiosClient.interceptors.response.use(
    (response) => response,
    (error) => {
        if (error.response?.status === 401 && !window.location.pathname.includes('/login')) {

            localStorage.removeItem('plantryUser');
            window.location.href = '/login';
        }
        return Promise.reject(error);
    }
);

export default axiosClient;
