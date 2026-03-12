import { useState, useEffect } from "react";
import AdminLayout from "../layouts/AdminLayout";
import StatCard from "../components/StatCard";
import ProjectsPage from "./ProjectsPage";
import WorkersPage from "./WorkersPage";
import PaymentsPage from "./PaymentsPage";
import AttendancePage from "./AttendancePage";
import LabourTypesPage from "./LabourTypesPage";
import { getProjects } from "../api/projectsApi";
import { getWorkers } from "../api/workersApi";

type PageId =
  | "dashboard"
  | "projects"
  | "workers"
  | "attendance"
  | "labour-types"
  | "payments";

const DashboardPage = () => {
  const [page, setPage] = useState<PageId>("dashboard");
  const [stats, setStats] = useState({
    activeProjects: 0,
    totalWorkers: 0,
    totalProjects: 0,
  });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const loadStats = async () => {
      try {
        const [projectsRes, workersRes] = await Promise.all([
          getProjects(),
          getWorkers(),
        ]);

        const activeProjects = projectsRes.data.filter(
          (p) => p.status === "ACTIVE"
        ).length;

        setStats({
          activeProjects,
          totalProjects: projectsRes.data.length,
          totalWorkers: workersRes.data.length,
        });
      } catch (err) {
        console.error("Failed to load stats", err);
      } finally {
        setLoading(false);
      }
    };

    if (page === "dashboard") {
      loadStats();
    }
  }, [page]);

  return (
    <AdminLayout currentPage={page} onNavigate={(p) => setPage(p as PageId)}>
      {page === "dashboard" && (
        <div className="space-y-6">
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <StatCard
              label="Active Projects"
              value={loading ? "..." : stats.activeProjects}
              subtitle={`${stats.totalProjects} total projects`}
            />
            <StatCard
              label="Total Workers"
              value={loading ? "..." : stats.totalWorkers}
              subtitle="All workers"
            />
            <StatCard
              label="Total Projects"
              value={loading ? "..." : stats.totalProjects}
              subtitle="All project statuses"
            />
          </div>
          <div className="mt-4 text-sm text-slate-400">
            Welcome to your labour & payroll admin dashboard. Use the sidebar to
            manage projects, workers, attendance, and payroll.
          </div>
        </div>
      )}

      {page === "projects" && <ProjectsPage />}
      {page === "workers" && <WorkersPage />}
      {page === "attendance" && <AttendancePage />}
      {page === "labour-types" && <LabourTypesPage />}
      {page === "payments" && <PaymentsPage />}
    </AdminLayout>
  );
};

export default DashboardPage;
