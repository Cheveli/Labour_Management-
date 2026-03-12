import { useEffect, useState } from "react";
import type {
  AttendanceRequestDto,
  AttendanceResponseDto,
} from "../api/attendanceApi";
import {
  markAttendance,
  getAttendanceForDateRange,
} from "../api/attendanceApi";
import { getWorkers } from "../api/workersApi";
import { getProjects } from "../api/projectsApi";
import type { WorkerResponseDto } from "../api/workersApi";
import type { Project } from "../api/projectsApi";

const AttendancePage = () => {
  const [attendance, setAttendance] = useState<AttendanceResponseDto[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [workers, setWorkers] = useState<WorkerResponseDto[]>([]);
  const [projects, setProjects] = useState<Project[]>([]);

  const [form, setForm] = useState<AttendanceRequestDto>({
    workerId: 0,
    projectId: 0,
    attendanceDate: new Date().toISOString().split("T")[0],
    status: "FULL_DAY",
    overtimeHours: null,
    overtimeAmount: null,
  });

  const [dateRange, setDateRange] = useState({
    startDate: new Date(Date.now() - 7 * 24 * 60 * 60 * 1000)
      .toISOString()
      .split("T")[0],
    endDate: new Date().toISOString().split("T")[0],
  });

  const loadWorkers = async () => {
    try {
      const res = await getWorkers();
      setWorkers(res.data);
    } catch (err) {
      console.error("Failed to load workers", err);
    }
  };

  const loadProjects = async () => {
    try {
      const res = await getProjects();
      setProjects(res.data);
    } catch (err) {
      console.error("Failed to load projects", err);
    }
  };

  const loadAttendance = async () => {
    if (!dateRange.startDate || !dateRange.endDate) return;
    setLoading(true);
    setError(null);
    try {
      const res = await getAttendanceForDateRange(
        dateRange.startDate,
        dateRange.endDate
      );
      setAttendance(res.data);
    } catch (err: any) {
      const msg =
        err?.response?.data?.message ||
        err?.response?.data?.error ||
        err?.message ||
        "Failed to load attendance";
      setError(String(msg));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadWorkers();
    loadProjects();
  }, []);

  useEffect(() => {
    loadAttendance();
  }, [dateRange.startDate, dateRange.endDate]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);

    if (!form.workerId || !form.projectId) {
      setError("Please select both worker and project");
      return;
    }

    try {
      const res = await markAttendance(form);
      setAttendance((prev) => [res.data, ...prev]);
      setForm({
        workerId: 0,
        projectId: 0,
        attendanceDate: new Date().toISOString().split("T")[0],
        status: "FULL_DAY",
        overtimeHours: null,
        overtimeAmount: null,
      });
      // Reload attendance to refresh the list
      loadAttendance();
    } catch (err: any) {
      const msg =
        err?.response?.data?.message ||
        err?.response?.data?.error ||
        err?.message ||
        "Failed to mark attendance";
      setError(String(msg));
    }
  };

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between gap-4">
        <div>
          <h1 className="text-xl font-semibold text-slate-50">Attendance</h1>
          <p className="text-sm text-slate-400">
            Mark daily attendance for workers on projects.
          </p>
        </div>
      </div>

      {error && (
        <div className="text-xs text-red-300 bg-red-900/40 border border-red-800 px-3 py-2 rounded-lg">
          {error}
        </div>
      )}

      <div className="grid lg:grid-cols-[1.2fr,2fr] gap-4">
        {/* Attendance Form */}
        <div className="rounded-2xl border border-slate-800 bg-slate-900/70 p-4">
          <div className="text-sm font-medium text-slate-100 mb-4">
            Mark Attendance
          </div>

          <form onSubmit={handleSubmit} className="space-y-3">
            <div>
              <label className="block text-xs font-medium text-slate-400 mb-1">
                Worker
              </label>
              <select
                className="w-full rounded-lg bg-slate-950 border border-slate-800 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-sky-500 focus:border-sky-500"
                value={form.workerId}
                onChange={(e) =>
                  setForm((f) => ({ ...f, workerId: Number(e.target.value) }))
                }
                required
              >
                <option value={0}>Select worker</option>
                {workers.map((w) => (
                  <option key={w.id} value={w.id}>
                    {w.fullName} ({w.workerType})
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="block text-xs font-medium text-slate-400 mb-1">
                Project
              </label>
              <select
                className="w-full rounded-lg bg-slate-950 border border-slate-800 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-sky-500 focus:border-sky-500"
                value={form.projectId}
                onChange={(e) =>
                  setForm((f) => ({
                    ...f,
                    projectId: Number(e.target.value),
                  }))
                }
                required
              >
                <option value={0}>Select project</option>
                {projects.map((p) => (
                  <option key={p.id} value={p.id}>
                    {p.projectName}
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="block text-xs font-medium text-slate-400 mb-1">
                Date
              </label>
              <input
                type="date"
                className="w-full rounded-lg bg-slate-950 border border-slate-800 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-sky-500 focus:border-sky-500"
                value={form.attendanceDate}
                onChange={(e) =>
                  setForm((f) => ({ ...f, attendanceDate: e.target.value }))
                }
                required
              />
            </div>

            <div>
              <label className="block text-xs font-medium text-slate-400 mb-1">
                Status
              </label>
              <select
                className="w-full rounded-lg bg-slate-950 border border-slate-800 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-sky-500 focus:border-sky-500"
                value={form.status}
                onChange={(e) =>
                  setForm((f) => ({
                    ...f,
                    status: e.target.value as "FULL_DAY" | "HALF_DAY",
                  }))
                }
                required
              >
                <option value="FULL_DAY">Full Day</option>
                <option value="HALF_DAY">Half Day</option>
              </select>
            </div>

            <div>
              <label className="block text-xs font-medium text-slate-400 mb-1">
                Overtime Hours (optional)
              </label>
              <input
                type="number"
                step="0.5"
                min="0"
                className="w-full rounded-lg bg-slate-950 border border-slate-800 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-sky-500 focus:border-sky-500"
                value={form.overtimeHours ?? ""}
                onChange={(e) =>
                  setForm((f) => ({
                    ...f,
                    overtimeHours: e.target.value
                      ? Number(e.target.value)
                      : null,
                  }))
                }
              />
            </div>

            <div>
              <label className="block text-xs font-medium text-slate-400 mb-1">
                Overtime Amount (optional)
              </label>
              <input
                type="number"
                step="0.01"
                min="0"
                className="w-full rounded-lg bg-slate-950 border border-slate-800 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-sky-500 focus:border-sky-500"
                value={form.overtimeAmount ?? ""}
                onChange={(e) =>
                  setForm((f) => ({
                    ...f,
                    overtimeAmount: e.target.value
                      ? Number(e.target.value)
                      : null,
                  }))
                }
              />
            </div>

            <button
              type="submit"
              className="w-full px-4 py-2 rounded-lg bg-sky-500 hover:bg-sky-400 text-slate-950 text-sm font-medium"
            >
              Mark Attendance
            </button>
          </form>
        </div>

        {/* Attendance List */}
        <div className="rounded-2xl border border-slate-800 bg-slate-900/70 overflow-hidden">
          <div className="border-b border-slate-800 px-4 py-3 flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wide text-slate-400">
              Attendance Records
            </span>
            <div className="flex gap-2">
              <input
                type="date"
                className="text-xs rounded-lg bg-slate-950 border border-slate-800 px-2 py-1 focus:outline-none focus:ring-2 focus:ring-sky-500"
                value={dateRange.startDate}
                onChange={(e) =>
                  setDateRange((d) => ({ ...d, startDate: e.target.value }))
                }
              />
              <span className="text-xs text-slate-500">to</span>
              <input
                type="date"
                className="text-xs rounded-lg bg-slate-950 border border-slate-800 px-2 py-1 focus:outline-none focus:ring-2 focus:ring-sky-500"
                value={dateRange.endDate}
                onChange={(e) =>
                  setDateRange((d) => ({ ...d, endDate: e.target.value }))
                }
              />
            </div>
          </div>
          <div className="max-h-[600px] overflow-auto">
            {loading ? (
              <div className="px-4 py-6 text-center text-xs text-slate-500">
                Loading...
              </div>
            ) : attendance.length === 0 ? (
              <div className="px-4 py-6 text-center text-xs text-slate-500">
                No attendance records found for the selected date range.
              </div>
            ) : (
              <table className="min-w-full text-sm">
                <thead className="bg-slate-900 sticky top-0">
                  <tr>
                    <th className="px-4 py-2 text-left font-medium text-slate-400">
                      Date
                    </th>
                    <th className="px-4 py-2 text-left font-medium text-slate-400">
                      Worker
                    </th>
                    <th className="px-4 py-2 text-left font-medium text-slate-400">
                      Project
                    </th>
                    <th className="px-4 py-2 text-left font-medium text-slate-400">
                      Status
                    </th>
                    <th className="px-4 py-2 text-left font-medium text-slate-400">
                      Overtime
                    </th>
                  </tr>
                </thead>
                <tbody>
                  {attendance.map((a) => (
                    <tr
                      key={a.id}
                      className="border-t border-slate-800 hover:bg-slate-900/70"
                    >
                      <td className="px-4 py-2 text-xs">
                        {new Date(a.attendanceDate).toLocaleDateString()}
                      </td>
                      <td className="px-4 py-2">{a.workerName}</td>
                      <td className="px-4 py-2 text-xs text-slate-400">
                        {a.projectName}
                      </td>
                      <td className="px-4 py-2">
                        <span
                          className={`inline-flex items-center rounded-full px-2 py-0.5 text-[11px] font-medium ${
                            a.status === "FULL_DAY"
                              ? "bg-emerald-500/15 text-emerald-300 border border-emerald-500/30"
                              : "bg-amber-500/15 text-amber-300 border border-amber-500/30"
                          }`}
                        >
                          {a.status}
                        </span>
                      </td>
                      <td className="px-4 py-2 text-xs text-slate-400">
                        {a.overtimeHours
                          ? `${a.overtimeHours}h (₹${a.overtimeAmount?.toFixed(2) || 0})`
                          : "—"}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default AttendancePage;

