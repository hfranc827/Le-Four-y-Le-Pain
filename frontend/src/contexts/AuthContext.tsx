
"use client";

import {
  createContext,
  useCallback,
  useSyncExternalStore,
  type ReactNode,
} from "react";

import { authService } from "@/services/auth.service";
import type {
  AuthResponse,
  LoginRequest,
  RegistroRequest,
  Usuario,
} from "@/types/auth.types";

interface AuthContextType {
  usuario: Usuario | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  login: (data: LoginRequest) => Promise<void>;
  register: (data: RegistroRequest) => Promise<void>;
  logout: () => Promise<void>;
}

const TOKEN_KEY = "delice_token";
const USER_KEY = "delice_user";
const AUTH_EVENT = "delice-auth-change";

function subscribe(callback: () => void) {
  window.addEventListener("storage", callback);
  window.addEventListener(AUTH_EVENT, callback);

  return () => {
    window.removeEventListener("storage", callback);
    window.removeEventListener(AUTH_EVENT, callback);
  };
}

function getSnapshot(): string | null {
  return localStorage.getItem(USER_KEY);
}

function getServerSnapshot(): undefined {
  return undefined;
}

function notifyAuthChange() {
  window.dispatchEvent(new Event(AUTH_EVENT));
}

export const AuthContext = createContext<AuthContextType | undefined>(
  undefined
);

export function AuthProvider({ children }: { children: ReactNode }) {
  const storedUser = useSyncExternalStore(
    subscribe,
    getSnapshot,
    getServerSnapshot
  );

  let usuario: Usuario | null = null;

  if (storedUser) {
    try {
      usuario = JSON.parse(storedUser) as Usuario;
    } catch {
      usuario = null;
    }
  }

  const saveSession = useCallback((data: AuthResponse) => {
    localStorage.setItem(TOKEN_KEY, data.token);
    localStorage.setItem(USER_KEY, JSON.stringify(data.usuario));
    notifyAuthChange();
  }, []);

  const login = useCallback(
    async (data: LoginRequest) => {
      const response = await authService.login(data);
      saveSession(response);
    },
    [saveSession]
  );

  const register = useCallback(
    async (data: RegistroRequest) => {
      const response = await authService.register(data);
      saveSession(response);
    },
    [saveSession]
  );

  const logout = useCallback(async () => {
    try {
      if (localStorage.getItem(TOKEN_KEY)) {
        await authService.logout();
      }
    } finally {
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem(USER_KEY);
      notifyAuthChange();
    }
  }, []);

  return (
    <AuthContext.Provider
      value={{
        usuario,
        isAuthenticated: usuario !== null,
        isLoading: storedUser === undefined,
        login,
        register,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}
