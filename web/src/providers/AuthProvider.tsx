import { createContext, useContext, useMemo, useState, type ReactNode } from "react";
import { AuthService } from "@/services/AuthService";
import type { LoginData, TokenData } from "@/types/auth";

const STORAGE_KEY = "live2ver.tokens";
type AuthContextValue = {
  tokens: TokenData | null;
  login: (credentials: LoginData) => Promise<void>;
  logout: () => void;
};

const AuthContext = createContext<AuthContextValue | null>(null);

function readTokens(): TokenData | null {
  try {
    const value = localStorage.getItem(STORAGE_KEY);
    return value ? (JSON.parse(value) as TokenData) : null;
  } catch {
    return null;
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [tokens, setTokens] = useState<TokenData | null>(readTokens);
  const value = useMemo<AuthContextValue>(() => ({
    tokens,
    async login(credentials) {
      const nextTokens = await AuthService.login(credentials);
      localStorage.setItem(STORAGE_KEY, JSON.stringify(nextTokens));
      setTokens(nextTokens);
    },
    logout() {
      const refreshToken = tokens?.refreshToken;
      if (refreshToken) {
        void AuthService.logout(refreshToken).catch(() => undefined);
      }
      localStorage.removeItem(STORAGE_KEY);
      setTokens(null);
    },
  }), [tokens]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const value = useContext(AuthContext);
  if (!value) throw new Error("useAuth must be used inside AuthProvider");
  return value;
}
