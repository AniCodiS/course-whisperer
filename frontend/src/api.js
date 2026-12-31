import axios from 'axios';

const api = axios.create({
    baseURL: process.env.REACT_APP_API_URL || 'http://localhost:8081/api'
});

// sessionStorage: closing the tab logs the user out
export const saveLogin = ({username, token}) => {
    sessionStorage.setItem('username', username);
    sessionStorage.setItem('token', token);
};

export const clearLogin = () => {
    sessionStorage.removeItem('username');
    sessionStorage.removeItem('token');
};

export const getUsername = () => sessionStorage.getItem('username');

export const isLoggedIn = () => sessionStorage.getItem('token') !== null;

export const errorMessage = (error) =>
    error.response?.data?.messageDescription || 'Something went wrong. Please try again.';

api.interceptors.request.use(config => {
    const token = sessionStorage.getItem('token');
    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
});

api.interceptors.response.use(response => response, error => {
    // The token has expired, so go back to the login page
    if (error.response?.status === 401 && isLoggedIn()) {
        clearLogin();
        window.location.assign('/');
    }
    return Promise.reject(error);
});

export default api;
