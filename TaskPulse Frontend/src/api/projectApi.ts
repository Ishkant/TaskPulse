import api from "./axios";
import type { Project } from "@/types/models";

export const fetchProjects = async (): Promise<Project[]> => {
  const res = await api.get("/api/v1/projects");
  return res.data.data;
};

export const createProjectApi = async (data: { name: string; description: string }): Promise<Project> => {
  const res = await api.post("/api/v1/projects", data);
  return res.data.data;
};

export const updateProjectApi = async (id: number, data: { name: string; description: string }): Promise<Project> => {
  const res = await api.put(`/api/v1/projects/${id}`, data);
  return res.data.data;
};

export const deleteProjectApi = async (id: number): Promise<void> => {
  await api.delete(`/api/v1/projects/${id}`);
};
