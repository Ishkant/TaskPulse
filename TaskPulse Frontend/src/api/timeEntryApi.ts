import api from "./axios";
import type { TimeEntry } from "@/types/models";

export const startTimerApi = async (taskId: number): Promise<TimeEntry> => {
  const res = await api.post("/api/v1/time-entries/start", { taskId });
  return res.data.data;
};

export const stopTimerApi = async (id: number): Promise<TimeEntry> => {
  const res = await api.post(`/api/v1/time-entries/stop/${id}`);
  return res.data.data;
};

export const getActiveTimerApi = async (): Promise<TimeEntry | null> => {
  const res = await api.get("/api/v1/time-entries/active");
  return res.data.data;
};

export const fetchTimeEntries = async (taskId?: number): Promise<TimeEntry[]> => {
  const res = await api.get("/api/v1/time-entries", { params: taskId ? { taskId } : {} });
  return res.data.data;
};
