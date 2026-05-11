import React, { useState, useEffect, useCallback } from "react";
import { Plus, Pencil, Trash2, Play, Square, Clock } from "lucide-react";
import { useAuth } from "@/context/AuthContext";
import { fetchTasks, createTaskApi, updateTaskApi, deleteTaskApi } from "@/api/taskApi";
import { startTimerApi, stopTimerApi, getActiveTimerApi } from "@/api/timeEntryApi";
import { fetchProjects } from "@/api/projectApi";
import { fetchUsers } from "@/api/userApi";
import type { Task } from "@/types/models";
import type { TimeEntry } from "@/types/models";
import type { Project } from "@/types/models";
import { cn } from "@/lib/utils";
import { toast } from "sonner";

const statusColors: Record<string, string> = {
  TODO: "bg-muted text-muted-foreground",
  IN_PROGRESS: "bg-warning/10 text-warning",
  DONE: "bg-success/10 text-success",
};

const priorityColors: Record<string, string> = {
  LOW: "bg-muted text-muted-foreground",
  MEDIUM: "bg-primary/10 text-primary",
  HIGH: "bg-destructive/10 text-destructive",
};

const LiveTimer: React.FC<{ startTime: string }> = ({ startTime }) => {
  const [elapsed, setElapsed] = useState(0);
  useEffect(() => {
    const interval = setInterval(() => {
      setElapsed(Math.floor((Date.now() - new Date(startTime).getTime()) / 1000));
    }, 1000);
    return () => clearInterval(interval);
  }, [startTime]);
  const h = Math.floor(elapsed / 3600);
  const m = Math.floor((elapsed % 3600) / 60);
  const s = elapsed % 60;
  return (
    <span className="font-heading tabular-nums text-primary font-semibold">
      {h.toString().padStart(2, "0")}:{m.toString().padStart(2, "0")}:{s.toString().padStart(2, "0")}
    </span>
  );
};

const TasksPage: React.FC = () => {
  const { user } = useAuth();
  const isAdmin = user?.role === "ADMIN";

  const [tasks, setTasks] = useState<Task[]>([]);
  const [loading, setLoading] = useState(true);
  const [activeTimer, setActiveTimer] = useState<TimeEntry | null>(null);
  const [showModal, setShowModal] = useState(false);
  const [editTask, setEditTask] = useState<Task | null>(null);
  const [filter, setFilter] = useState<string>("ALL");

  const loadData = useCallback(async () => {
    try {
      const [tasksRes, timerRes] = await Promise.all([
        fetchTasks({ status: filter !== "ALL" ? filter : undefined, page: 0, size: 100 }),
        getActiveTimerApi(),
      ]);
      setTasks(tasksRes.content);
      setActiveTimer(timerRes);
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Failed to load tasks");
    } finally {
      setLoading(false);
    }
  }, [filter]);

  useEffect(() => {
    setLoading(true);
    loadData();
  }, [loadData]);

  const handleDelete = async (id: number) => {
    try {
      await deleteTaskApi(id);
      toast.success("Task deleted");
      loadData();
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Failed to delete task");
    }
  };

  const handleStatusChange = async (id: number, status: Task["status"]) => {
    try {
      await updateTaskApi(id, { status });
      toast.success("Status updated");
      loadData();
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Failed to update status");
    }
  };

  const handleStartTimer = async (taskId: number) => {
    if (activeTimer) {
      toast.error("Stop the current timer first");
      return;
    }
    try {
      const entry = await startTimerApi(taskId);
      setActiveTimer(entry);
      toast.success("Timer started");
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Failed to start timer");
    }
  };

  const handleStopTimer = async () => {
    if (!activeTimer) return;
    try {
      await stopTimerApi(activeTimer.id);
      setActiveTimer(null);
      toast.success("Timer stopped");
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Failed to stop timer");
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center py-20">
        <div className="h-8 w-8 animate-spin rounded-full border-4 border-primary border-t-transparent" />
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="font-heading text-2xl font-bold">Tasks</h1>
          <p className="text-sm text-muted-foreground">{isAdmin ? "Manage all tasks" : "Your assigned tasks"}</p>
        </div>
        <button
          onClick={() => { setEditTask(null); setShowModal(true); }}
          className="flex items-center gap-2 rounded-lg bg-primary px-4 py-2.5 text-sm font-medium text-primary-foreground hover:bg-primary/90 transition-colors"
        >
          <Plus className="h-4 w-4" /> New Task
        </button>
      </div>

      {/* Active timer banner */}
      {activeTimer && (
        <div className="flex items-center justify-between rounded-xl border-2 border-primary/30 bg-primary/5 p-4">
          <div className="flex items-center gap-3">
            <Clock className="h-5 w-5 text-primary animate-pulse-slow" />
            <div>
              <p className="text-sm font-medium">Timer running on: <strong>{activeTimer.taskTitle}</strong></p>
              <LiveTimer startTime={activeTimer.startTime} />
            </div>
          </div>
          <button
            onClick={handleStopTimer}
            className="flex items-center gap-2 rounded-lg bg-destructive px-4 py-2 text-sm font-medium text-destructive-foreground hover:bg-destructive/90 transition-colors"
          >
            <Square className="h-4 w-4" /> Stop Timer
          </button>
        </div>
      )}

      {/* Filters */}
      <div className="flex gap-2">
        {["ALL", "TODO", "IN_PROGRESS", "DONE"].map((s) => (
          <button
            key={s}
            onClick={() => setFilter(s)}
            className={cn(
              "rounded-lg px-3 py-1.5 text-xs font-medium transition-colors",
              filter === s ? "bg-primary text-primary-foreground" : "bg-muted text-muted-foreground hover:bg-muted/80"
            )}
          >
            {s.replace("_", " ")}
          </button>
        ))}
      </div>

      {/* Table */}
      <div className="overflow-auto rounded-xl border bg-card">
        <table className="w-full text-sm">
          <thead>
            <tr className="border-b bg-muted/50 text-left">
              <th className="px-4 py-3 font-medium">Title</th>
              <th className="px-4 py-3 font-medium">Status</th>
              <th className="px-4 py-3 font-medium">Priority</th>
              <th className="px-4 py-3 font-medium">Assigned To</th>
              <th className="px-4 py-3 font-medium">Due Date</th>
              <th className="px-4 py-3 font-medium">Timer</th>
              <th className="px-4 py-3 font-medium">Actions</th>
            </tr>
          </thead>
          <tbody>
            {tasks.map((task) => {
              const isTimerOnThis = activeTimer?.taskId === task.id;
              return (
                <tr key={task.id} className={cn("border-b last:border-0 hover:bg-muted/30 transition-colors", isTimerOnThis && "bg-primary/5")}>
                  <td className="px-4 py-3">
                    <div>
                      <p className="font-medium">{task.title}</p>
                      <p className="text-xs text-muted-foreground line-clamp-1">{task.description}</p>
                    </div>
                  </td>
                  <td className="px-4 py-3">
                    <select
                      value={task.status}
                      onChange={(e) => handleStatusChange(task.id, e.target.value as Task["status"])}
                      className={cn("rounded-md px-2 py-1 text-xs font-medium border-0 cursor-pointer", statusColors[task.status])}
                    >
                      <option value="TODO">TODO</option>
                      <option value="IN_PROGRESS">IN PROGRESS</option>
                      <option value="DONE">DONE</option>
                    </select>
                  </td>
                  <td className="px-4 py-3">
                    <span className={cn("rounded-md px-2 py-1 text-xs font-medium", priorityColors[task.priority])}>
                      {task.priority}
                    </span>
                  </td>
                  <td className="px-4 py-3 text-sm">{task.assignedUserName || "Unassigned"}</td>
                  <td className="px-4 py-3 text-sm">{task.dueDate}</td>
                  <td className="px-4 py-3">
                    {isTimerOnThis ? (
                      <div className="flex items-center gap-2">
                        <LiveTimer startTime={activeTimer!.startTime} />
                        <button
                          onClick={handleStopTimer}
                          className="flex h-7 w-7 items-center justify-center rounded-full bg-destructive text-destructive-foreground hover:bg-destructive/90 transition-colors"
                          title="Stop timer"
                        >
                          <Square className="h-3.5 w-3.5" />
                        </button>
                      </div>
                    ) : task.status !== "DONE" ? (
                      <button
                        onClick={() => handleStartTimer(task.id)}
                        disabled={!!activeTimer}
                        className={cn(
                          "flex h-7 w-7 items-center justify-center rounded-full transition-colors",
                          activeTimer ? "bg-muted text-muted-foreground cursor-not-allowed" : "bg-success text-success-foreground hover:bg-success/90"
                        )}
                        title="Start timer"
                      >
                        <Play className="h-3.5 w-3.5" />
                      </button>
                    ) : (
                      <span className="text-xs text-muted-foreground">—</span>
                    )}
                  </td>
                  <td className="px-4 py-3">
                    <div className="flex gap-1">
                      {isAdmin && (
                        <>
                          <button
                            onClick={() => { setEditTask(task); setShowModal(true); }}
                            className="rounded-md p-1.5 hover:bg-muted transition-colors"
                          >
                            <Pencil className="h-4 w-4 text-muted-foreground" />
                          </button>
                          <button
                            onClick={() => handleDelete(task.id)}
                            className="rounded-md p-1.5 hover:bg-destructive/10 transition-colors"
                          >
                            <Trash2 className="h-4 w-4 text-destructive" />
                          </button>
                        </>
                      )}
                    </div>
                  </td>
                </tr>
              );
            })}
            {tasks.length === 0 && (
              <tr>
                <td colSpan={7} className="px-4 py-8 text-center text-muted-foreground">No tasks found</td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      {/* Modal */}
      {showModal && <TaskModal task={editTask} onClose={() => setShowModal(false)} onSave={loadData} isAdmin={isAdmin} />}
    </div>
  );
};

const TaskModal: React.FC<{ task: Task | null; onClose: () => void; onSave: () => void; isAdmin: boolean }> = ({ task, onClose, onSave, isAdmin }) => {
  const { user } = useAuth();
  const [projects, setProjects] = useState<Project[]>([]);
  const [employees, setEmployees] = useState<{ id: number; name: string }[]>([]);
  const [title, setTitle] = useState(task?.title || "");
  const [description, setDescription] = useState(task?.description || "");
  const [status, setStatus] = useState<Task["status"]>(task?.status || "TODO");
  const [priority, setPriority] = useState<Task["priority"]>(task?.priority || "MEDIUM");
  const [projectId, setProjectId] = useState(task?.projectId || 0);
  const [assignedUserId, setAssignedUserId] = useState<number | string>(task?.assignedUserId || "");
  const [dueDate, setDueDate] = useState(task?.dueDate || "");
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    fetchProjects().then((p) => {
      setProjects(p);
      if (!task && p.length > 0 && !projectId) setProjectId(p[0].id);
    }).catch(() => {});
    if (isAdmin) {
      fetchUsers().then((u) => setEmployees(u.filter(usr => usr.role === "EMPLOYEE").map(usr => ({ id: usr.id, name: usr.name })))).catch(() => {});
    }
  }, []);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    try {
      if (task) {
        // Employee can only update status
        if (isAdmin) {
          await updateTaskApi(task.id, { title, description, status, priority, projectId, assignedUserId: assignedUserId ? Number(assignedUserId) : null, dueDate });
        } else {
          await updateTaskApi(task.id, { status });
        }
        toast.success("Task updated");
      } else {
        await createTaskApi({
          title,
          description,
          status,
          priority,
          projectId,
          assignedUserId: isAdmin && assignedUserId ? Number(assignedUserId) : null,
          dueDate,
        });
        toast.success("Task created");
      }
      onSave();
      onClose();
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Failed to save task");
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-foreground/20 backdrop-blur-sm" onClick={onClose}>
      <div className="w-full max-w-lg rounded-2xl border bg-card p-6 shadow-xl" onClick={(e) => e.stopPropagation()}>
        <h2 className="mb-4 font-heading text-lg font-semibold">{task ? "Edit Task" : "Create Task"}</h2>
        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="mb-1 block text-sm font-medium">Title</label>
            <input value={title} onChange={(e) => setTitle(e.target.value)} className="w-full rounded-lg border bg-background px-3 py-2 text-sm outline-none ring-ring focus:ring-2" required />
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium">Description</label>
            <textarea value={description} onChange={(e) => setDescription(e.target.value)} className="w-full rounded-lg border bg-background px-3 py-2 text-sm outline-none ring-ring focus:ring-2" rows={3} />
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="mb-1 block text-sm font-medium">Status</label>
              <select value={status} onChange={(e) => setStatus(e.target.value as Task["status"])} className="w-full rounded-lg border bg-background px-3 py-2 text-sm">
                <option value="TODO">To Do</option>
                <option value="IN_PROGRESS">In Progress</option>
                <option value="DONE">Done</option>
              </select>
            </div>
            <div>
              <label className="mb-1 block text-sm font-medium">Priority</label>
              <select value={priority} onChange={(e) => setPriority(e.target.value as Task["priority"])} className="w-full rounded-lg border bg-background px-3 py-2 text-sm">
                <option value="LOW">Low</option>
                <option value="MEDIUM">Medium</option>
                <option value="HIGH">High</option>
              </select>
            </div>
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="mb-1 block text-sm font-medium">Project</label>
              <select value={projectId} onChange={(e) => setProjectId(Number(e.target.value))} className="w-full rounded-lg border bg-background px-3 py-2 text-sm">
                {projects.map((p) => <option key={p.id} value={p.id}>{p.name}</option>)}
              </select>
            </div>
            {isAdmin ? (
              <div>
                <label className="mb-1 block text-sm font-medium">Assign To</label>
                <select value={assignedUserId} onChange={(e) => setAssignedUserId(e.target.value)} className="w-full rounded-lg border bg-background px-3 py-2 text-sm">
                  <option value="">Unassigned</option>
                  {employees.map((u) => <option key={u.id} value={u.id}>{u.name}</option>)}
                </select>
              </div>
            ) : (
              <div>
                <label className="mb-1 block text-sm font-medium">Assigned To</label>
                <input value={user?.name || ""} disabled className="w-full rounded-lg border bg-muted px-3 py-2 text-sm" />
              </div>
            )}
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium">Due Date</label>
            <input type="date" value={dueDate} onChange={(e) => setDueDate(e.target.value)} className="w-full rounded-lg border bg-background px-3 py-2 text-sm outline-none ring-ring focus:ring-2" />
          </div>
          <div className="flex justify-end gap-3">
            <button type="button" onClick={onClose} className="rounded-lg px-4 py-2 text-sm font-medium text-muted-foreground hover:bg-muted transition-colors">Cancel</button>
            <button type="submit" disabled={saving} className="rounded-lg bg-primary px-4 py-2 text-sm font-medium text-primary-foreground hover:bg-primary/90 transition-colors disabled:opacity-50">
              {saving ? "Saving..." : task ? "Update" : "Create"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default TasksPage;
