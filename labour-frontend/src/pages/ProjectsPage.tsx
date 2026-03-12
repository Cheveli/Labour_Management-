import { useEffect, useState } from "react";
import type { Project, ProjectRequest } from "../api/projectsApi";
import {
  createProject,
  deleteProject,
  getProjects,
  updateProject,
} from "../api/projectsApi";
import ProjectForm from "../components/ProjectForm";

const ProjectsPage = () => {
  const [projects, setProjects] = useState<Project[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [selected, setSelected] = useState<Project | null>(null);
  const [mode, setMode] = useState<"NONE" | "CREATE" | "EDIT">("NONE");

  const loadProjects = async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await getProjects();
      setProjects(res.data);
    } catch (err: any) {
      setError(err?.response?.data || "Failed to load projects");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadProjects();
  }, []);

  const handleCreate = async (payload: ProjectRequest) => {
    setError(null);
    try {
      const res = await createProject(payload);
      setProjects((prev) => [...prev, res.data]);
      setMode("NONE");
    } catch (err: any) {
      setError(err?.response?.data || "Failed to create project");
    }
  };

  const handleUpdate = async (payload: ProjectRequest) => {
    if (!selected) return;
    setError(null);
    try {
      const res = await updateProject(selected.id, payload);
      setProjects((prev) =>
        prev.map((p) => (p.id === selected.id ? res.data : p))
      );
      setMode("NONE");
      setSelected(null);
    } catch (err: any) {
      setError(err?.response?.data || "Failed to update project");
    }
  };

  const handleDelete = async (project: Project) => {
    if (!window.confirm(`Delete project "${project.projectName}"?`)) return;
    try {
      await deleteProject(project.id);
      setProjects((prev) => prev.filter((p) => p.id !== project.id));
    } catch (err: any) {
      setError(err?.response?.data || "Failed to delete project");
    }
  };

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between gap-4">
        <div>
          <h1 className="text-xl font-semibold text-slate-50">Projects</h1>
          <p className="text-sm text-slate-400">
            Manage active, inactive and completed sites.
          </p>
        </div>
        <button
          onClick={() => {
            setMode("CREATE");
            setSelected(null);
          }}
          className="px-4 py-2 rounded-lg bg-sky-500 hover:bg-sky-400 text-slate-950 text-sm font-medium"
        >
          + New Project
        </button>
      </div>

      {error && (
        <div className="text-xs text-red-300 bg-red-900/40 border border-red-800 px-3 py-2 rounded-lg">
          {error}
        </div>
      )}

      <div className="grid lg:grid-cols-[2fr,1.2fr] gap-4">
        <div className="rounded-2xl border border-slate-800 bg-slate-900/70 overflow-hidden">
          <div className="border-b border-slate-800 px-4 py-3 flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wide text-slate-400">
              All Projects
            </span>
            {loading && (
              <span className="text-xs text-slate-500">Loading...</span>
            )}
          </div>
          <div className="max-h-[420px] overflow-auto">
            <table className="min-w-full text-sm">
              <thead className="bg-slate-900 sticky top-0">
                <tr>
                  <th className="px-4 py-2 text-left font-medium text-slate-400">
                    Name
                  </th>
                  <th className="px-4 py-2 text-left font-medium text-slate-400">
                    Address
                  </th>
                  <th className="px-4 py-2 text-left font-medium text-slate-400">
                    Status
                  </th>
                  <th className="px-4 py-2 text-right font-medium text-slate-400">
                    Actions
                  </th>
                </tr>
              </thead>
              <tbody>
                {projects.map((p) => (
                  <tr
                    key={p.id}
                    className="border-t border-slate-800 hover:bg-slate-900/70"
                  >
                    <td className="px-4 py-2">{p.projectName}</td>
                    <td className="px-4 py-2 text-slate-400 text-xs">
                      {p.projectAddress}
                    </td>
                    <td className="px-4 py-2">
                      <span
                        className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-[11px] font-medium ${
                          p.status === "ACTIVE"
                            ? "bg-emerald-500/15 text-emerald-300 border border-emerald-500/30"
                            : p.status === "COMPLETED"
                            ? "bg-sky-500/15 text-sky-300 border border-sky-500/30"
                            : "bg-amber-500/15 text-amber-300 border border-amber-500/30"
                        }`}
                      >
                        {p.status}
                      </span>
                    </td>
                    <td className="px-4 py-2 text-right space-x-2">
                      <button
                        onClick={() => {
                          setSelected(p);
                          setMode("EDIT");
                        }}
                        className="text-xs px-2 py-1 rounded-lg border border-slate-700 text-slate-200 hover:bg-slate-800"
                      >
                        Edit
                      </button>
                      <button
                        onClick={() => handleDelete(p)}
                        className="text-xs px-2 py-1 rounded-lg border border-red-800 text-red-300 hover:bg-red-900/50"
                      >
                        Delete
                      </button>
                    </td>
                  </tr>
                ))}
                {projects.length === 0 && !loading && (
                  <tr>
                    <td
                      colSpan={4}
                      className="px-4 py-6 text-center text-xs text-slate-500"
                    >
                      No projects yet. Click “New Project” to create one.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </div>

        <div>
          {mode === "NONE" && (
            <div className="h-full flex items-center justify-center text-xs text-slate-500 border border-dashed border-slate-700 rounded-2xl">
              Select a project to edit or click “New Project”.
            </div>
          )}
          {mode === "CREATE" && (
            <ProjectForm
              onSubmit={handleCreate}
              onCancel={() => setMode("NONE")}
            />
          )}
          {mode === "EDIT" && selected && (
            <ProjectForm
              initial={selected}
              onSubmit={handleUpdate}
              onCancel={() => {
                setMode("NONE");
                setSelected(null);
              }}
            />
          )}
        </div>
      </div>
    </div>
  );
};

export default ProjectsPage;
