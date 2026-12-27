// Only the login token is kept in the browser. All data comes from the Spring Boot API.
export const SESSION = 'mm_session_v2';
export const loadSession = () => { try { return JSON.parse(localStorage.getItem(SESSION) || sessionStorage.getItem(SESSION)); } catch { return null; } };
export const clearSession = () => { localStorage.removeItem(SESSION); sessionStorage.removeItem(SESSION); };
export const saveSession = (s, remember) => { clearSession(); (remember ? localStorage : sessionStorage).setItem(SESSION, JSON.stringify(s)); };
