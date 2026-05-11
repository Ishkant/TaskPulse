export interface Project {
  id: number;
  name: string;
  description: string;
  createdAt: string;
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

export const projects: Project[] = [
  { id: 1, name: "Website Redesign", description: "Complete redesign of company website", createdAt: "2025-01-15" },
  { id: 2, name: "Mobile App", description: "Build cross-platform mobile application", createdAt: "2025-02-01" },
  { id: 3, name: "API Integration", description: "Third-party API integration project", createdAt: "2025-03-10" },
];

export const tasks: Task[] = [
  { id: 1, title: "Design homepage mockup", description: "Create Figma mockup for the new homepage", status: "DONE", priority: "HIGH", projectId: 1, assignedUserId: 3, assignedUserName: "Sarah Designer", createdAt: "2025-01-20", dueDate: "2025-02-15" },
  { id: 2, title: "Implement user auth", description: "Build login and registration flow", status: "IN_PROGRESS", priority: "HIGH", projectId: 1, assignedUserId: 2, assignedUserName: "John Developer", createdAt: "2025-01-25", dueDate: "2025-03-01" },
  { id: 3, title: "Setup CI/CD pipeline", description: "Configure automated deployment", status: "TODO", priority: "MEDIUM", projectId: 2, assignedUserId: 2, assignedUserName: "John Developer", createdAt: "2025-02-05", dueDate: "2025-03-15" },
  { id: 4, title: "Write API documentation", description: "Document all REST endpoints", status: "TODO", priority: "LOW", projectId: 3, assignedUserId: null, assignedUserName: null, createdAt: "2025-03-12", dueDate: "2025-04-01" },
  { id: 5, title: "Unit tests for auth module", description: "Write comprehensive tests", status: "IN_PROGRESS", priority: "MEDIUM", projectId: 1, assignedUserId: 4, assignedUserName: "Mike Tester", createdAt: "2025-02-10", dueDate: "2025-03-20" },
  { id: 6, title: "Database schema design", description: "Design the database for mobile app", status: "DONE", priority: "HIGH", projectId: 2, assignedUserId: 2, assignedUserName: "John Developer", createdAt: "2025-02-03", dueDate: "2025-02-20" },
  { id: 7, title: "Payment gateway integration", description: "Integrate Stripe payment processing", status: "TODO", priority: "HIGH", projectId: 3, assignedUserId: 3, assignedUserName: "Sarah Designer", createdAt: "2025-03-15", dueDate: "2025-04-10" },
  { id: 8, title: "Performance optimization", description: "Optimize page load times", status: "IN_PROGRESS", priority: "MEDIUM", projectId: 1, assignedUserId: 4, assignedUserName: "Mike Tester", createdAt: "2025-03-01", dueDate: "2025-04-05" },
];

export const timeEntries: TimeEntry[] = [
  { id: 1, taskId: 1, taskTitle: "Design homepage mockup", userId: 3, startTime: "2025-02-10T09:00:00", endTime: "2025-02-10T12:30:00", duration: 210 },
  { id: 2, taskId: 2, taskTitle: "Implement user auth", userId: 2, startTime: "2025-02-15T10:00:00", endTime: "2025-02-15T14:00:00", duration: 240 },
  { id: 3, taskId: 2, taskTitle: "Implement user auth", userId: 2, startTime: "2025-02-16T09:00:00", endTime: null, duration: null },
  { id: 4, taskId: 5, taskTitle: "Unit tests for auth module", userId: 4, startTime: "2025-02-20T08:00:00", endTime: "2025-02-20T11:00:00", duration: 180 },
  { id: 5, taskId: 6, taskTitle: "Database schema design", userId: 2, startTime: "2025-02-05T09:00:00", endTime: "2025-02-05T17:00:00", duration: 480 },
  { id: 6, taskId: 8, taskTitle: "Performance optimization", userId: 4, startTime: "2025-03-02T10:00:00", endTime: "2025-03-02T15:00:00", duration: 300 },
];
