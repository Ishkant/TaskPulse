import api from "./axios";

export interface UserWithStats {
  id: number;
  name: string;
  email: string;
  role: string;
  taskCount: number;
  hoursLogged: number;
}

export const fetchUsers = async (): Promise<UserWithStats[]> => {
  const res = await api.get("/api/v1/users");
  return res.data.data;
};
