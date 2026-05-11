import api from "./axios";

export interface DashboardStats {
  totalTasks: number;
  completedTasks: number;
  inProgressTasks: number;
  overdueTasks: number;
  activeTimer: {
    id: number;
    taskId: number;
    taskTitle: string;
    startTime: string;
  } | null;
  tasksByStatus: { name: string; value: number }[];
  tasksByProject: { name: string; tasks: number }[];
}

export const fetchDashboardStats = async (): Promise<DashboardStats> => {
  const res = await api.get("/api/v1/dashboard/stats");
  return res.data.data;
};
