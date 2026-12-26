
import api from "./api";
import type {
  AuthResponse,
  LoginRequest,
  RegistroRequest,
} from "@/types/auth.types";

export const authService = {
  // Iniciar sesión
  async login(data: LoginRequest): Promise<AuthResponse> {
    const response = await api.post<AuthResponse>(
      "/auth/login",
      data
    );

    return response.data;
  },

  // Registrar usuario
  async register(data: RegistroRequest): Promise<AuthResponse> {
    const response = await api.post<AuthResponse>(
      "/auth/registro",
      data
    );

    return response.data;
  },

  // Cerrar sesión
  async logout(): Promise<void> {
    await api.post("/auth/logout");
  },
};
