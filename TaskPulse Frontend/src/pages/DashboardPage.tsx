import React, { useState, useEffect } from "react";
import { LayoutDashboard, CheckSquare, Clock, AlertTriangle } from "lucide-react";
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, PieChart, Pie, Cell } from "recharts";
import StatCard from "@/components/StatCard";
import { useAuth } from "@/context/AuthContext";
import { fetchDashboardStats, type DashboardStats } from "@/api/dashboardApi";
import { toast } from "sonner";

const COLORS = [
  "hsl(200, 65%, 35%)",
  "hsl(175, 50%, 55%)",
  "hsl(195, 45%, 45%)",
  "hsl(160, 60%, 40%)",
];

const DashboardPage: React.FC = () => {
  const { user } = useAuth();
  const [stats, setStats] = useState<DashboardStats | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchDashboardStats()
      .then(setStats)
      .catch((err) => toast.error(err.response?.data?.message || "Failed to load dashboard"))
      .finally(() => setLoading(false));
  }, []);

  if (loading) {
    return (
      <div className="flex items-center justify-center py-20">
        <div className="h-8 w-8 animate-spin rounded-full border-4 border-primary border-t-transparent" />
      </div>
    );
  }

  if (!stats) return <p className="text-center text-muted-foreground py-20">Failed to load dashboard data.</p>;

  return (
    <div className="space-y-6">
      <div>
        <h1 className="font-heading text-2xl font-bold">Dashboard</h1>
        <p className="text-sm text-muted-foreground">Welcome back, {user?.name}</p>
      </div>

      {/* Stats */}
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <StatCard title="Total Tasks" value={stats.totalTasks} icon={CheckSquare} variant="primary" />
        <StatCard title="Completed" value={stats.completedTasks} icon={LayoutDashboard} variant="success" />
        <StatCard title="In Progress" value={stats.inProgressTasks} icon={Clock} variant="warning" />
        <StatCard title="Overdue" value={stats.overdueTasks} icon={AlertTriangle} variant="default" />
      </div>

      {/* Active timer */}
      {stats.activeTimer && (
        <div className="rounded-xl border border-warning/30 bg-warning/5 p-4 flex items-center gap-3">
          <Clock className="h-5 w-5 text-warning animate-pulse-slow" />
          <div>
            <p className="text-sm font-medium">Active Timer</p>
            <p className="text-xs text-muted-foreground">
              Working on: <strong>{stats.activeTimer.taskTitle}</strong> — Started at{" "}
              {new Date(stats.activeTimer.startTime).toLocaleTimeString()}
            </p>
          </div>
        </div>
      )}

      {/* Charts */}
      <div className="grid gap-6 lg:grid-cols-2">
        <div className="rounded-xl border bg-card p-5">
          <h3 className="mb-4 font-heading text-sm font-semibold">Task Status Distribution</h3>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie
                  data={stats.tasksByStatus}
                  cx="50%"
                  cy="50%"
                  innerRadius={60}
                  outerRadius={90}
                  paddingAngle={4}
                  dataKey="value"
                >
                  {stats.tasksByStatus.map((_, i) => (
                    <Cell key={i} fill={COLORS[i % COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip />
              </PieChart>
            </ResponsiveContainer>
          </div>
          <div className="mt-2 flex justify-center gap-4">
            {stats.tasksByStatus.map((s, i) => (
              <div key={s.name} className="flex items-center gap-1.5 text-xs">
                <div className="h-2.5 w-2.5 rounded-full" style={{ backgroundColor: COLORS[i % COLORS.length] }} />
                {s.name} ({s.value})
              </div>
            ))}
          </div>
        </div>

        <div className="rounded-xl border bg-card p-5">
          <h3 className="mb-4 font-heading text-sm font-semibold">Tasks by Project</h3>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={stats.tasksByProject}>
                <XAxis dataKey="name" tick={{ fontSize: 12 }} />
                <YAxis allowDecimals={false} tick={{ fontSize: 12 }} />
                <Tooltip />
                <Bar dataKey="tasks" fill="hsl(200, 65%, 35%)" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>
    </div>
  );
};

export default DashboardPage;
