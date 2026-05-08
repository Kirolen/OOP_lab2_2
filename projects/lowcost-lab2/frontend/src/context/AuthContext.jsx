import { createContext, useContext, useEffect, useMemo, useState } from "react";
import { getCurrentUser, loginUser, registerUser } from "../api/authApi";

const AuthContext = createContext(null);

const TOKEN_KEY = "lowcost_lab2_token";
const USER_KEY = "lowcost_lab2_user";

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem(TOKEN_KEY) || "");
  const [user, setUser] = useState(() => {
    const raw = localStorage.getItem(USER_KEY);
    return raw ? JSON.parse(raw) : null;
  });
  const [isLoading, setIsLoading] = useState(false);

  useEffect(() => {
    async function restoreUser() {
      const storedToken = localStorage.getItem(TOKEN_KEY);

      if (!storedToken || user) {
        return;
      }

      try {
        setIsLoading(true);
        const currentUser = await getCurrentUser(storedToken);
        setToken(storedToken);
        setUser(currentUser);
        localStorage.setItem(USER_KEY, JSON.stringify(currentUser));
      } catch {
        logout();
      } finally {
        setIsLoading(false);
      }
    }

    restoreUser();
  }, [user]);

  async function login(payload) {
    setIsLoading(true);

    try {
      const data = await loginUser(payload);

      localStorage.setItem(TOKEN_KEY, data.token);
      localStorage.setItem(USER_KEY, JSON.stringify(data));

      setToken(data.token);
      setUser(data);

      return data;
    } finally {
      setIsLoading(false);
    }
  }

  async function register(payload) {
    setIsLoading(true);

    try {
      const data = await registerUser(payload);

      localStorage.setItem(TOKEN_KEY, data.token);
      localStorage.setItem(USER_KEY, JSON.stringify(data));

      setToken(data.token);
      setUser(data);

      return data;
    } finally {
      setIsLoading(false);
    }
  }

  function logout() {
    setToken("");
    setUser(null);
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
  }

  const authToken = token || localStorage.getItem(TOKEN_KEY) || "";
  const authUser = user || (() => {
    const raw = localStorage.getItem(USER_KEY);
    return raw ? JSON.parse(raw) : null;
  })();

  const value = useMemo(
    () => ({
      token: authToken,
      user: authUser,
      isAuthenticated: Boolean(authToken),
      isLoading,
      login,
      register,
      logout
    }),
    [authToken, authUser, isLoading]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);

  if (!context) {
    throw new Error("useAuth must be used within AuthProvider");
  }

  return context;
}