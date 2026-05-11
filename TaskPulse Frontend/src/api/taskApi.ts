import api from "./axios";
import type { Task } from "@/types/models";

export interface PagedResponse<T> {
  content: T[];
  totalPages: number;
  totalElements: number;
  number: number;
  size: number;
}

export const fetchTasks = async (params?: {
  status?: string;
  priority?: string;
  projectId?: number;
  page?: number;
  size?: number;
}): Promise<PagedResponse<Task>> => {
  const res = await api.get("/api/v1/tasks", { params });
  return res.data.data;
};

export const createTaskApi = async (data: {
  title: string;
  description: string;
  status: string;
  priority: string;
  projectId: number;
  assignedUserId?: number | null;
  dueDate: string;
}): Promise<Task> => {
  const res = await api.post("/api/v1/tasks", data);
  return res.data.data;
};

export const updateTaskApi = async (id: number, data: Partial<Task>): Promise<Task> => {
  const res = await api.put(`/api/v1/tasks/${id}`, data);
  return res.data.data;
};

export const deleteTaskApi = async (id: number): Promise<void> => {
  await api.delete(`/api/v1/tasks/${id}`);
};
