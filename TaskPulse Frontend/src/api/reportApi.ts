import api from "./axios";

export interface ReportData {
  totalTasks: number;
  completedTasks: number;
  totalHours: number;
  userProductivity: { name: string; completed: number; inProgress: number; hours: number }[];
  projectStats: { name: string; total: number; completed: number }[];
}

export const fetchReports = async (userId?: string, projectId?: string): Promise<ReportData> => {
  const params: Record<string, string> = {};
  if (userId && userId !== "all") params.userId = userId;
  if (projectId && projectId !== "all") params.projectId = projectId;
  const res = await api.get("/api/v1/reports", { params });
  return res.data.data;
};
