export interface Project {
  id: number;
  name: string;
  description: string;
  createdAt: string;
  taskCount?: number;
}

export interface Task {
  id: number;
  title: string;
  description: string;
  status: "TODO" | "IN_PROGRESS" | "DONE";
  priority: "LOW" | "MEDIUM" | "HIGH";
  projectId: number;
  assignedUserId: number | null;
  assignedUserName: string | null;
  createdAt: string;
  dueDate: string;
}

export interface TimeEntry {
  id: number;
  taskId: number;
  taskTitle: string;
  userId: number;
  startTime: string;
  endTime: string | null;
  duration: number | null; // minutes
}
