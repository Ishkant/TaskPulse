import api from "./axios";
import type { Role } from "@/context/AuthContext";

export interface LoginResponse {
  token: string;
  id: number;
  name: string;
  email: string;
  role: Role;
}

export const loginApi = async (email: string, password: string): Promise<LoginResponse> => {
  const res = await api.post("/api/v1/auth/login", { email, password });
  return res.data.data;
};

export const registerApi = async (name: string, email: string, password: string, role: Role) => {
  const res = await api.post("/api/v1/auth/register", { name, email, password, role });
  return res.data.data;
};

export const getMeApi = async (): Promise<LoginResponse> => {
  const res = await api.get("/api/v1/auth/me");
  return res.data.data;
};
