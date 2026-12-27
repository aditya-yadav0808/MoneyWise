import axios from 'axios';
import { clearSession, loadSession } from './storageService';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api',
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' },
});

api.interceptors.request.use((config) => {
  const token = loadSession()?.token;
  // Auth endpoints must work even if an old token has expired.
  if (token && !config.url.startsWith('/auth/')) config.headers.Authorization = `Bearer ${token}`;
  return config;
});
api.interceptors.response.use(
  (res) => res,
  (err) => {
    if (err.response?.status === 401 && !err.config.url.startsWith('/auth/')) { clearSession(); window.location.assign('/login'); }
    const message = err.response?.data?.message || (err.request ? 'Cannot reach the server. Please try again.' : err.message);
    return Promise.reject(Object.assign(err, { userMessage: message }));
  },
);
export default api;
