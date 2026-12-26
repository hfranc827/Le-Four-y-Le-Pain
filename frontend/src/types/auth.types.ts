
export type RolUsuario = "ADMINISTRADOR" | "USUARIO";

export interface Usuario {
  id: number;
  nombres: string;
  apellidos: string;
  email: string;
  telefono: string;
  rol: RolUsuario;
  activo: boolean;
  fechaCreacion: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegistroRequest {
  nombres: string;
  apellidos: string;
  email: string;
  password: string;
  telefono: string;
}

export interface AuthResponse {
  token: string;
  tipo: string;
  usuario: Usuario;
}
