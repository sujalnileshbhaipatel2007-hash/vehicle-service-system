import { createContext, useContext, useEffect, useState, type ReactNode } from 'react';
import { api, ApiError, setUnauthorizedHandler, token } from './api';
import type { Me } from './types';
import { clearCache } from './ui';

interface Auth {
  user: Me | null; isAdmin: boolean; notice: string;
  login: (email: string, password: string) => Promise<void>; logout: () => void;
}
const Ctx = createContext<Auth>(null!);
export const useAuth = () => useContext(Ctx);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<Me | null>(null);
  const [checking, setChecking] = useState(!!token.get());
  const [notice, setNotice] = useState('');
  const [error, setError] = useState('');

  const logout = () => { token.clear(); setUser(null); setNotice(''); };

  useEffect(() => {
    setUnauthorizedHandler(() => {
      token.clear(); setUser(null); setNotice('Your session ended. Sign in again.');
    });
    if (!token.get()) return;
    api.me().then(setUser)
        .catch((e: ApiError) => { if (e.status !== 401) setError(e.message); })
        .finally(() => setChecking(false));
  }, []);

  async function login(email: string, password: string) {
    token.set(await api.login(email, password));
    clearCache();
    setUser(await api.me());
    setNotice('');
  }

  if (checking) return <p className="state">Loading…</p>;
  if (error && !user && token.get())
    return <div className="state error"><p>{error}</p><button onClick={() => location.reload()}>Try again</button></div>;
  return <Ctx.Provider value={{ user, isAdmin: user?.role === 'ADMIN', notice, login, logout }}>{children}</Ctx.Provider>;
}