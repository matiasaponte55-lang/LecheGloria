import React, { createContext, useContext, useState } from 'react';
import { GloriaUser } from '../types';
import { api } from '../services/api';

interface AuthContextValue {
  user: GloriaUser | null;
  login: (email: string, password: string) => Promise<void>;
  logout: () => void;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<GloriaUser | null>(() => {
    const raw = localStorage.getItem('gloria_user');
    return raw ? (JSON.parse(raw) as GloriaUser) : null;
  });

  const login = async (email: string, password: string) => {
    const res = await api.login(email, password);
    localStorage.setItem('gloria_jwt', res.token);
    localStorage.setItem('gloria_user', JSON.stringify(res.user));
    setUser(res.user);
  };

  const logout = () => {
    localStorage.removeItem('gloria_jwt');
    localStorage.removeItem('gloria_user');
    setUser(null);
  };

  return <AuthContext.Provider value={{ user, login, logout }}>{children}</AuthContext.Provider>;
};

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth debe usarse dentro de AuthProvider');
  return ctx;
}
