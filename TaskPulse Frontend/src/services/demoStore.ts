import { projects, tasks, timeEntries, type Project, type Task, type TimeEntry } from "./mockData";

// Mutable in-memory store for demo mode
let _projects = [...projects];
let _tasks = [...tasks];
let _timeEntries = [...timeEntries];
let _nextId = 100;

const nextId = () => ++_nextId;

// Projects
export const getProjects = () => [..._projects];
export const getProject = (id: number) => _projects.find((p) => p.id === id);
export const createProject = (data: Omit<Project, "id" | "createdAt">) => {
  const p: Project = { ...data, id: nextId(), createdAt: new Date().toISOString().slice(0, 10) };
  _projects.push(p);
  return p;
};
export const updateProject = (id: number, data: Partial<Project>) => {
  _projects = _projects.map((p) => (p.id === id ? { ...p, ...data } : p));
  return _projects.find((p) => p.id === id)!;
};
export const deleteProject = (id: number) => {
  _projects = _projects.filter((p) => p.id !== id);
};

// Tasks
export const getTasks = () => [..._tasks];
export const getTask = (id: number) => _tasks.find((t) => t.id === id);
export const createTask = (data: Omit<Task, "id" | "createdAt">) => {
  const t: Task = { ...data, id: nextId(), createdAt: new Date().toISOString().slice(0, 10) };
  _tasks.push(t);
  return t;
};
export const updateTask = (id: number, data: Partial<Task>) => {
  _tasks = _tasks.map((t) => (t.id === id ? { ...t, ...data } : t));
  return _tasks.find((t) => t.id === id)!;
};
export const deleteTask = (id: number) => {
  _tasks = _tasks.filter((t) => t.id !== id);
};

// Time Entries
export const getTimeEntries = () => [..._timeEntries];
export const getActiveTimer = (userId: number) => _timeEntries.find((te) => te.userId === userId && !te.endTime);
export const startTimer = (taskId: number, userId: number) => {
  const task = _tasks.find((t) => t.id === taskId);
  const entry: TimeEntry = {
    id: nextId(),
    taskId,
    taskTitle: task?.title || "Unknown",
    userId,
    startTime: new Date().toISOString(),
    endTime: null,
    duration: null,
  };
  _timeEntries.push(entry);
  return entry;
};
export const stopTimer = (id: number) => {
  _timeEntries = _timeEntries.map((te) => {
    if (te.id === id) {
      const endTime = new Date().toISOString();
      const duration = Math.round((new Date(endTime).getTime() - new Date(te.startTime).getTime()) / 60000);
      return { ...te, endTime, duration };
    }
    return te;
  });
  return _timeEntries.find((te) => te.id === id)!;
};
export const getTimeEntriesForTask = (taskId: number) => _timeEntries.filter((te) => te.taskId === taskId);
