import React, { useState, useEffect } from "react";
import { Play, Square, Clock } from "lucide-react";
import { useAuth } from "@/context/AuthContext";
import { fetchTasks } from "@/api/taskApi";
import { startTimerApi, stopTimerApi, getActiveTimerApi, fetchTimeEntries } from "@/api/timeEntryApi";
import type { Task, TimeEntry } from "@/types/models";
import { cn } from "@/lib/utils";
import { toast } from "sonner";

const TimeTrackingPage: React.FC = () => {
  const { user } = useAuth();
  const [activeTimer, setActiveTimer] = useState<TimeEntry | null>(null);
  const [myTasks, setMyTasks] = useState<Task[]>([]);
  const [timeEntries, setTimeEntries] = useState<TimeEntry[]>([]);
  const [loading, setLoading] = useState(true);
  const [elapsed, setElapsed] = useState(0);

  const loadData = async () => {
    try {
      const [tasksRes, timerRes, entriesRes] = await Promise.all([
        fetchTasks({ page: 0, size: 100 }),
        getActiveTimerApi(),
        fetchTimeEntries(),
      ]);
      setMyTasks(tasksRes.content);
      setActiveTimer(timerRes);
      setTimeEntries(entriesRes);
    } catch (err: any) {
      toast.error(err.response?.data?.message || "Failed to load data");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { loadData(); }, []);

  useEffect(() => {
    if (!activeTimer) { setElapsed(0); return; }
    const interval = setInterval(() => {
      setElapsed(Math.floor((Date.now() - new Date(activeTimer.startTime).getTime()) / 1000));
    }, 1000);
    return () => clearInterval(interval);
  }, [activeTimer]);

  const formatTime = (seconds: number) => {
    const h = Math.floor(seconds / 3600);
    const m = Math.floor((seconds % 3600) / 60);
    const s = seconds % 60;
    return `${h.toString().padStart(2, "0")}:${m.toString().padStart(2, "0")}:${s.toString().padStart(2, "0")}`;
  };

  const handleStart = async (taskId: number) => {
    if (activeTimer) {
      toast.error("Stop current timer first");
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

  const handleStop = async () => {
    if (!activeTimer) return;
    try {
      await stopTimerApi(activeTimer.id);
      setActiveTimer(null);
      toast.success("Timer stopped");
      loadData(); // refresh entries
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
      <div>
        <h1 className="font-heading text-2xl font-bold">Time Tracking</h1>
        <p className="text-sm text-muted-foreground">Track time spent on your tasks</p>
      </div>

      {/* Active timer display */}
      {activeTimer && (
        <div className="rounded-xl border-2 border-primary/30 bg-primary/5 p-6">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-sm font-medium text-muted-foreground">Currently tracking</p>
              <p className="mt-1 font-heading text-lg font-semibold">{activeTimer.taskTitle}</p>
            </div>
            <div className="flex items-center gap-4">
              <div className="text-right">
                <p className="font-heading text-3xl font-bold tabular-nums text-primary">{formatTime(elapsed)}</p>
              </div>
              <button
                onClick={handleStop}
                className="flex h-12 w-12 items-center justify-center rounded-full bg-destructive text-destructive-foreground hover:bg-destructive/90 transition-colors"
              >
                <Square className="h-5 w-5" />
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Start timer for tasks */}
      <div>
        <h3 className="mb-3 font-heading text-sm font-semibold">Start Timer</h3>
        <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
          {myTasks.filter((t) => t.status !== "DONE").map((task) => (
            <div key={task.id} className="flex items-center justify-between rounded-xl border bg-card p-4 hover:shadow-sm transition-shadow">
              <div className="min-w-0 flex-1">
                <p className="truncate text-sm font-medium">{task.title}</p>
                <p className="text-xs text-muted-foreground">{task.status.replace("_", " ")}</p>
              </div>
              <button
                onClick={() => handleStart(task.id)}
                disabled={!!activeTimer}
                className={cn(
                  "ml-3 flex h-9 w-9 shrink-0 items-center justify-center rounded-full transition-colors",
                  activeTimer ? "bg-muted text-muted-foreground cursor-not-allowed" : "bg-success text-success-foreground hover:bg-success/90"
                )}
              >
                <Play className="h-4 w-4" />
              </button>
            </div>
          ))}
        </div>
      </div>

      {/* Time entries log */}
      <div>
        <h3 className="mb-3 font-heading text-sm font-semibold">Time Log</h3>
        <div className="overflow-auto rounded-xl border bg-card">
          <table className="w-full text-sm">
            <thead>
              <tr className="border-b bg-muted/50 text-left">
                <th className="px-4 py-3 font-medium">Task</th>
                <th className="px-4 py-3 font-medium">Start</th>
                <th className="px-4 py-3 font-medium">End</th>
                <th className="px-4 py-3 font-medium">Duration</th>
              </tr>
            </thead>
            <tbody>
              {timeEntries.map((te) => (
                <tr key={te.id} className="border-b last:border-0 hover:bg-muted/30 transition-colors">
                  <td className="px-4 py-3 font-medium">{te.taskTitle}</td>
                  <td className="px-4 py-3">{new Date(te.startTime).toLocaleString()}</td>
                  <td className="px-4 py-3">{te.endTime ? new Date(te.endTime).toLocaleString() : <span className="flex items-center gap-1 text-success"><Clock className="h-3 w-3 animate-pulse-slow" /> Running</span>}</td>
                  <td className="px-4 py-3">{te.duration ? `${Math.floor(te.duration / 60)}h ${te.duration % 60}m` : "—"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};

export default TimeTrackingPage;
