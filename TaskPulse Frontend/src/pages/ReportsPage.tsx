import React, { useState, useEffect } from "react";
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer } from "recharts";
import { fetchReports, type ReportData } from "@/api/reportApi";
import { fetchProjects } from "@/api/projectApi";
import { fetchUsers } from "@/api/userApi";
import type { Project } from "@/types/models";
import { toast } from "sonner";

const ReportsPage: React.FC = () => {
  const [filterUser, setFilterUser] = useState<string>("all");
  const [filterProject, setFilterProject] = useState<string>("all");
  const [projects, setProjects] = useState<Project[]>([]);
  const [employees, setEmployees] = useState<{ id: number; name: string }[]>([]);
  const [reportData, setReportData] = useState<ReportData | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      fetchProjects().catch(() => []),
      fetchUsers().catch(() => []),
    ]).then(([p, u]) => {
      setProjects(p);
      setEmployees(u.filter(usr => usr.role === "EMPLOYEE").map(usr => ({ id: usr.id, name: usr.name })));
    });
  }, []);

  useEffect(() => {
    setLoading(true);
    fetchReports(filterUser, filterProject)
      .then(setReportData)
      .catch((err) => toast.error(err.response?.data?.message || "Failed to load reports"))
      .finally(() => setLoading(false));
  }, [filterUser, filterProject]);

  if (loading && !reportData) {
    return (
      <div className="flex items-center justify-center py-20">
        <div className="h-8 w-8 animate-spin rounded-full border-4 border-primary border-t-transparent" />
      </div>
    );
  }

  if (!reportData) return <p className="text-center text-muted-foreground py-20">Failed to load report data.</p>;

  return (
    <div className="space-y-6">
      <div>
        <h1 className="font-heading text-2xl font-bold">Reports & Analytics</h1>
        <p className="text-sm text-muted-foreground">Productivity insights and metrics</p>
      </div>

      {/* Filters */}
      <div className="flex gap-4">
        <div>
          <label className="mb-1 block text-xs font-medium text-muted-foreground">User</label>
          <select value={filterUser} onChange={(e) => setFilterUser(e.target.value)} className="rounded-lg border bg-card px-3 py-2 text-sm">
            <option value="all">All Users</option>
            {employees.map((u) => <option key={u.id} value={u.id}>{u.name}</option>)}
          </select>
        </div>
        <div>
          <label className="mb-1 block text-xs font-medium text-muted-foreground">Project</label>
          <select value={filterProject} onChange={(e) => setFilterProject(e.target.value)} className="rounded-lg border bg-card px-3 py-2 text-sm">
            <option value="all">All Projects</option>
            {projects.map((p) => <option key={p.id} value={p.id}>{p.name}</option>)}
          </select>
        </div>
      </div>

      {/* Summary */}
      <div className="grid gap-4 sm:grid-cols-3">
        <div className="rounded-xl border bg-card p-5 text-center">
          <p className="text-sm text-muted-foreground">Total Tasks</p>
          <p className="mt-1 font-heading text-3xl font-bold">{reportData.totalTasks}</p>
        </div>
        <div className="rounded-xl border bg-card p-5 text-center">
          <p className="text-sm text-muted-foreground">Completed</p>
          <p className="mt-1 font-heading text-3xl font-bold text-success">{reportData.completedTasks}</p>
        </div>
        <div className="rounded-xl border bg-card p-5 text-center">
          <p className="text-sm text-muted-foreground">Total Hours Logged</p>
          <p className="mt-1 font-heading text-3xl font-bold text-primary">{reportData.totalHours}h</p>
        </div>
      </div>

      {/* Charts */}
      <div className="grid gap-6 lg:grid-cols-2">
        <div className="rounded-xl border bg-card p-5">
          <h3 className="mb-4 font-heading text-sm font-semibold">User Productivity</h3>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={reportData.userProductivity}>
                <XAxis dataKey="name" tick={{ fontSize: 12 }} />
                <YAxis allowDecimals={false} tick={{ fontSize: 12 }} />
                <Tooltip />
                <Bar dataKey="completed" fill="hsl(160, 60%, 40%)" name="Completed" radius={[4, 4, 0, 0]} />
                <Bar dataKey="inProgress" fill="hsl(38, 92%, 50%)" name="In Progress" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="rounded-xl border bg-card p-5">
          <h3 className="mb-4 font-heading text-sm font-semibold">Hours by User</h3>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={reportData.userProductivity}>
                <XAxis dataKey="name" tick={{ fontSize: 12 }} />
                <YAxis tick={{ fontSize: 12 }} />
                <Tooltip />
                <Bar dataKey="hours" fill="hsl(200, 65%, 35%)" name="Hours" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="rounded-xl border bg-card p-5 lg:col-span-2">
          <h3 className="mb-4 font-heading text-sm font-semibold">Project Completion</h3>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={reportData.projectStats}>
                <XAxis dataKey="name" tick={{ fontSize: 12 }} />
                <YAxis allowDecimals={false} tick={{ fontSize: 12 }} />
                <Tooltip />
                <Bar dataKey="total" fill="hsl(210, 20%, 88%)" name="Total" radius={[4, 4, 0, 0]} />
                <Bar dataKey="completed" fill="hsl(175, 50%, 55%)" name="Completed" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ReportsPage;
