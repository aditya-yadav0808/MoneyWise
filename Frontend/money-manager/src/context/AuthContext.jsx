// JWT authentication. Roles are enforced by the server; the client guard is only for navigation.
import { createContext, useCallback, useContext, useMemo } from 'react';
import { useAppData } from './AppDataContext';
import api from '../services/api';
import { saveSession } from '../services/storageService';

const Ctx = createContext(null);
export const useAuth = () => useContext(Ctx);
export const DEMO_ACCOUNTS = { user: { email: 'user@demo.com', password: 'User@123' }, admin: { email: 'admin@demo.com', password: 'Admin@123' } };

export function AuthProvider({ children }) {
  const { data, act } = useAppData();
  const user = useMemo(() => data.users.find((u) => u.id === data.me) || null, [data.me, data.users]);

  const start = useCallback(async (path, body, remember) => {
    try {
      const res = (await api.post(path, body)).data;
      saveSession({ token: res.token }, remember);
      await act.load();
      return { ok: true, user: res.user };
    } catch (e) { return { ok: false, error: e.userMessage }; }
  }, [act]);

  const login = useCallback(({ email, password, remember }) => start('/auth/login', { email, password }, remember), [start]);
  const register = useCallback(({ name, email, password }) => start('/auth/register', { name, email, password }, false), [start]);
  const changePassword = useCallback(async (current, next) => {
    try { await api.post('/me/password', { current, next }); return { ok: true }; } catch (e) { return { ok: false, error: e.userMessage }; }
  }, []);
  const logout = useCallback(() => act.signOut(), [act]);

  const value = useMemo(() => ({ user, login, register, logout, changePassword }), [user, login, register, logout, changePassword]);
  return <Ctx.Provider value={value}>{children}</Ctx.Provider>;
}
