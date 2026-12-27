// Central data layer. State mirrors the server: actions update the screen first, then call the API.
// If a call fails, the data is reloaded from the server and the error is shown.
import { createContext, useContext, useEffect, useMemo, useRef, useState } from 'react';
import api from '../services/api';
import { clearSession, loadSession } from '../services/storageService';

const Ctx = createContext(null);
export const useAppData = () => useContext(Ctx);
export const uid = (p = 'id') => `${p}_${Date.now().toString(36)}${Math.random().toString(36).slice(2, 7)}`;

const EMPTY = {
  me: null, users: [], transactions: [], budgets: [], categories: [], goals: [], recurring: [], audit: [], notifState: {},
  appConfig: { appName: 'MoneyWise', allowRegistration: true, defaultCurrency: 'INR', maintenanceBanner: false, sessionTimeoutMin: 30 },
};

const sameTx = (a, b) =>
  (b.recurringId && a.recurringId === b.recurringId && a.dueDate === b.dueDate) ||
  (a.userId === b.userId && a.type === b.type && a.amount === b.amount && a.categoryId === b.categoryId && a.date === b.date && a.paymentMethod === b.paymentMethod && a.description === b.description);

export function AppDataProvider({ children }) {
  const [data, setData] = useState(EMPTY);
  const [ready, setReady] = useState(false);
  const ref = useRef(data); // always-current snapshot
  const queue = useRef(Promise.resolve()); // keeps writes in order

  const act = useMemo(() => {
    const set = (fn) => { ref.current = fn(ref.current); setData(ref.current); };
    const load = async () => {
      if (loadSession()?.token) {
        const next = (await api.get('/bootstrap')).data;
        set(() => ({ ...EMPTY, ...next }));
      } else {
        const appConfig = (await api.get('/config')).data;
        set(() => ({ ...EMPTY, appConfig }));
      }
    };
    const send = (request) => {
      const result = queue.current.then(request).then(() => ({ ok: true })).catch(async (e) => {
        await load().catch(() => {});
        window.alert(e.userMessage || 'Something went wrong.');
        return { ok: false, error: e.userMessage };
      });
      queue.current = result;
      return result;
    };
    const upd = (k, fn) => set((d) => ({ ...d, [k]: fn(d[k]) }));
    const crud = (k, p, path) => ({
      add: (item) => { const n = { ...item, id: uid(p) }; upd(k, (l) => [n, ...l]); send(() => api.post(path, n)); return n; },
      update: (id, patch) => {
        const n = { ...ref.current[k].find((x) => x.id === id), ...patch };
        upd(k, (l) => l.map((x) => (x.id === id ? n : x)));
        send(() => api.put(`${path}/${id}`, n));
      },
      remove: (id) => { upd(k, (l) => l.filter((x) => x.id !== id)); send(() => api.delete(`${path}/${id}`)); },
    });
    const tx = crud('transactions', 'tx', '/transactions');
    const budgets = crud('budgets', 'bud', '/budgets');
    const goals = crud('goals', 'goal', '/savings-goals');
    const recurring = crud('recurring', 'rec', '/recurring-transactions');
    const categories = crud('categories', 'cat', '/categories');
    const isAdmin = () => ref.current.users.find((u) => u.id === ref.current.me)?.role === 'admin';
    const thenReload = (request) => send(async () => { await request(); if (isAdmin()) await load(); });

    /** Adds transactions, skipping duplicates. Returns the added list. */
    const addTransactions = (list) => {
      const known = [...ref.current.transactions]; const added = [];
      list.forEach((t) => {
        if (known.some((x) => sameTx(x, t))) return;
        const n = { ...t, id: t.recurringId ? `tx_${t.recurringId}_${t.dueDate}` : uid('tx'), createdAt: new Date().toISOString() };
        known.unshift(n); added.push(n);
      });
      if (added.length) {
        upd('transactions', (l) => [...added, ...l]);
        added.forEach((n) => send(() => api.post('/transactions', n)));
      }
      return added;
    };

    return {
      load,
      signOut: () => { clearSession(); set((d) => ({ ...EMPTY, appConfig: d.appConfig })); },
      audit: () => {}, // the server writes the audit log
      addTransactions,
      addTransaction: (t) => addTransactions([t])[0] || null,
      updateTransaction: tx.update, deleteTransaction: tx.remove,
      addBudget: budgets.add, updateBudget: budgets.update, deleteBudget: budgets.remove,
      addGoal: goals.add, updateGoal: goals.update, deleteGoal: goals.remove,
      addRecurring: recurring.add, updateRecurring: recurring.update, deleteRecurring: recurring.remove,
      addCategory: (c) => { const n = { ...c, id: uid('cat') }; upd('categories', (l) => [n, ...l]); thenReload(() => api.post('/categories', n)); return n; },
      updateCategory: (id, patch) => {
        const n = { ...ref.current.categories.find((x) => x.id === id), ...patch };
        upd('categories', (l) => l.map((x) => (x.id === id ? n : x)));
        thenReload(() => api.put(`/categories/${id}`, n));
      },
      deleteCategory: (id, toId) => {
        set((d) => ({
          ...d,
          categories: d.categories.filter((c) => c.id !== id),
          transactions: toId ? d.transactions.map((t) => (t.categoryId === id ? { ...t, categoryId: toId } : t)) : d.transactions,
          recurring: toId ? d.recurring.map((r) => (r.categoryId === id ? { ...r, categoryId: toId } : r)) : d.recurring,
          budgets: d.budgets.filter((b) => b.categoryId !== id),
        }));
        send(() => api.delete(`/categories/${id}`, { params: { to: toId || undefined } }));
      },
      updateUser: (id, patch) => {
        upd('users', (l) => l.map((x) => (x.id === id ? { ...x, ...patch } : x)));
        const admin = patch.role || patch.status;
        return thenReload(() => api.patch(admin ? `/admin/users/${id}` : '/me', patch));
      },
      updateConfig: (patch) => { const n = { ...ref.current.appConfig, ...patch }; upd('appConfig', () => n); thenReload(() => api.put('/admin/config', n)); },
      setNotifState: (userId, fn) => {
        const n = fn(ref.current.notifState[userId] || { read: [], cleared: [] });
        upd('notifState', (s) => ({ ...s, [userId]: n }));
        send(() => api.put('/me/notifications', n));
      },
    };
  }, []);

  useEffect(() => { act.load().catch(() => {}).finally(() => setReady(true)); }, [act]);

  const value = useMemo(() => ({ data, act }), [data, act]);
  if (!ready) return <p className="p-8 text-center text-sm text-slate-500" role="status">Loading…</p>;
  return <Ctx.Provider value={value}>{children}</Ctx.Provider>;
}
