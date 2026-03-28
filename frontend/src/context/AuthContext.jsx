import { createContext, useContext, useEffect, useMemo, useState } from "react";
import api from "../lib/api";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => window.localStorage.getItem("splitsmart_token"));
  const [user, setUser] = useState(() => {
    const stored = window.localStorage.getItem("splitsmart_user");
    return stored ? JSON.parse(stored) : null;
  });
  const [ready, setReady] = useState(false);

  useEffect(() => {
    async function bootstrap() {
      if (!token) {
        setReady(true);
        return;
      }
      try {
        const { data } = await api.get("/users/me");
        setUser((current) => current ?? {
          id: data.id,
          fullName: data.fullName,
          email: data.email,
          avatarColor: data.avatarColor,
          currencyPreference: data.currencyPreference,
        });
      } catch {
        logout();
      } finally {
        setReady(true);
      }
    }
    bootstrap();
  }, [token]);

  const persistSession = (authResponse) => {
    window.localStorage.setItem("splitsmart_token", authResponse.token);
    window.localStorage.setItem("splitsmart_user", JSON.stringify(authResponse.user));
    setToken(authResponse.token);
    setUser(authResponse.user);
  };

  const login = async (payload) => {
    const { data } = await api.post("/auth/login", payload);
    persistSession(data);
    return data;
  };

  const signup = async (payload) => {
    const { data } = await api.post("/auth/register", payload);
    persistSession(data);
    return data;
  };

  const logout = () => {
    window.localStorage.removeItem("splitsmart_token");
    window.localStorage.removeItem("splitsmart_user");
    setToken(null);
    setUser(null);
  };

  const refreshUser = async () => {
    const { data } = await api.get("/users/me");
    const nextUser = {
      id: data.id,
      fullName: data.fullName,
      email: data.email,
      avatarColor: data.avatarColor,
      currencyPreference: data.currencyPreference,
    };
    window.localStorage.setItem("splitsmart_user", JSON.stringify(nextUser));
    setUser(nextUser);
    return data;
  };

  const value = useMemo(() => ({ user, token, ready, login, signup, logout, refreshUser, isAuthenticated: Boolean(token) }), [user, token, ready]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth must be used within AuthProvider");
  }
  return context;
}
