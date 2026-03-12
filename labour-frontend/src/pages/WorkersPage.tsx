import { useEffect, useState } from "react";
import type {
  WorkerResponseDto,
  WorkerCreateUpdateRequestDto,
} from "../api/workersApi";
import {
  createWorker,
  deleteWorker,
  getWorkers,
  updateWorker,
  assignWorkerToProject,
} from "../api/workersApi";
import { getProjects } from "../api/projectsApi";
import { getLabourTypes } from "../api/labourTypesApi";
import type { LabourTypeResponseDto } from "../api/labourTypesApi";

type FormMode = "NONE" | "CREATE" | "EDIT";

type ProjectOption = { id: number; name: string };

const WorkersPage = () => {
  const [workers, setWorkers] = useState<WorkerResponseDto[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const [formMode, setFormMode] = useState<FormMode>("NONE");
  const [selected, setSelected] = useState<WorkerResponseDto | null>(null);

  const [projectsOptions, setProjectsOptions] = useState<ProjectOption[]>([]);
  const [labourTypes, setLabourTypes] = useState<LabourTypeResponseDto[]>([]);

  const [form, setForm] = useState<WorkerCreateUpdateRequestDto>({
    fullName: "",
    phoneNumber: "",
    workerType: "LABOUR",
    labourTypeId: 0,
    perDaySalary: null,
  });

  const [assignProjectId, setAssignProjectId] = useState<number | null>(null);

  const loadWorkers = async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await getWorkers();
      setWorkers(res.data);
    } catch (err: any) {
      const msg =
        err?.response?.data?.message ||
        err?.response?.data?.error ||
        err?.message ||
        "Failed to load workers";
      setError(String(msg));
    } finally {
      setLoading(false);
    }
  };

  const loadProjectsOptions = async () => {
    try {
      const res = await getProjects();
      setProjectsOptions(
        res.data.map((p) => ({ id: p.id, name: p.projectName }))
      );
    } catch {
      // ignore for now
    }
  };

  const loadLabourTypes = async () => {
    try {
      const res = await getLabourTypes();
      setLabourTypes(res.data);
      // Set default labourTypeId based on workerType
      if (res.data.length > 0 && form.workerType) {
        const matchingType = res.data.find(
          (lt) => lt.typeCode === form.workerType
        );
        if (matchingType) {
          setForm((f) => ({ ...f, labourTypeId: matchingType.id }));
        }
      }
    } catch {
      // ignore for now
    }
  };

  useEffect(() => {
    loadWorkers();
    loadProjectsOptions();
    loadLabourTypes();
  }, []);

  // Update labourTypeId when workerType changes
  useEffect(() => {
    if (labourTypes.length > 0 && form.workerType) {
      const matchingType = labourTypes.find(
        (lt) => lt.typeCode === form.workerType
      );
      if (matchingType) {
        setForm((f) => ({ ...f, labourTypeId: matchingType.id }));
      }
    }
  }, [form.workerType, labourTypes]);

  const openCreateForm = () => {
    setSelected(null);
    const defaultType = labourTypes.find((lt) => lt.typeCode === "LABOUR");
    setForm({
      fullName: "",
      phoneNumber: "",
      workerType: "LABOUR",
      labourTypeId: defaultType?.id || 0,
      perDaySalary: null,
    });
    setAssignProjectId(null);
    setFormMode("CREATE");
  };

  const openEditForm = (w: WorkerResponseDto) => {
    setSelected(w);
    const matchingType = labourTypes.find((lt) => lt.typeCode === w.workerType);
    setForm({
      fullName: w.fullName,
      phoneNumber: w.phoneNumber,
      workerType: w.workerType,
      labourTypeId: matchingType?.id || 0,
      perDaySalary: w.perDaySalary ?? null,
    });
    setAssignProjectId(null);
    setFormMode("EDIT");
  };

  const handleSave = async () => {
    setError(null);
    if (!form.fullName.trim()) {
      setError("Worker full name is required");
      return;
    }
    if (!form.phoneNumber.trim()) {
      setError("Phone number is required");
      return;
    }

    try {
      let saved: WorkerResponseDto;
      if (formMode === "CREATE") {
        const res = await createWorker(form);
        saved = res.data;
        setWorkers((prev) => [...prev, saved]);
      } else if (formMode === "EDIT" && selected) {
        const res = await updateWorker(selected.id, form);
        saved = res.data;
        setWorkers((prev) =>
          prev.map((w) => (w.id === selected.id ? saved : w))
        );
      } else {
        return;
      }

      // If user chose a project for assignment, call /assign
      if (assignProjectId != null) {
        const assignRes = await assignWorkerToProject({
          workerId: saved.id,
          projectId: assignProjectId,
        });
        const updated = assignRes.data;
        setWorkers((prev) =>
          prev.map((w) => (w.id === updated.id ? updated : w))
        );
      }

      setFormMode("NONE");
      setSelected(null);
      setAssignProjectId(null);
    } catch (err: any) {
      const msg =
        err?.response?.data?.message ||
        err?.response?.data?.error ||
        err?.message ||
        "Failed to save worker";
      setError(String(msg));
    }
  };

  const handleDelete = async (w: WorkerResponseDto) => {
    if (!window.confirm(`Delete worker "${w.fullName}"?`)) return;
    try {
      await deleteWorker(w.id);
      setWorkers((prev) => prev.filter((x) => x.id !== w.id));
    } catch (err: any) {
      const msg =
        err?.response?.data?.message ||
        err?.response?.data?.error ||
        err?.message ||
        "Failed to delete worker";
      setError(String(msg));
    }
  };

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between gap-4">
        <div>
          <h1 className="text-xl font-semibold text-slate-50">Workers</h1>
          <p className="text-sm text-slate-400">
            Manage labour, assign them to projects and set per-day salary.
          </p>
        </div>
        <button
          onClick={openCreateForm}
          className="px-4 py-2 rounded-lg bg-sky-500 hover:bg-sky-400 text-slate-950 text-sm font-medium"
        >
          + New Worker
        </button>
      </div>

      {error && (
        <div className="text-xs text-red-300 bg-red-900/40 border border-red-800 px-3 py-2 rounded-lg">
          {error}
        </div>
      )}

      <div className="grid lg:grid-cols-[2fr,1.2fr] gap-4">
        {/* Workers table */}
        <div className="rounded-2xl border border-slate-800 bg-slate-900/70 overflow-hidden">
          <div className="border-b border-slate-800 px-4 py-3 flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wide text-slate-400">
              All Workers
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
                    Phone
                  </th>
                  <th className="px-4 py-2 text-left font-medium text-slate-400">
                    Type
                  </th>
                  <th className="px-4 py-2 text-left font-medium text-slate-400">
                    Per-day
                  </th>
                  <th className="px-4 py-2 text-left font-medium text-slate-400">
                    Project
                  </th>
                  <th className="px-4 py-2 text-right font-medium text-slate-400">
                    Actions
                  </th>
                </tr>
              </thead>
              <tbody>
                {workers.map((w) => (
                  <tr
                    key={w.id}
                    className="border-t border-slate-800 hover:bg-slate-900/70"
                  >
                    <td className="px-4 py-2">{w.fullName}</td>
                    <td className="px-4 py-2 text-xs text-slate-400">
                      {w.phoneNumber}
                    </td>
                    <td className="px-4 py-2 text-xs text-slate-400">
                      {w.workerType}
                    </td>
                    <td className="px-4 py-2">
                      <span className="text-xs">
                        {w.perDaySalary != null
                          ? `₹ ${Number(w.perDaySalary).toFixed(2)}`
                          : "—"}
                      </span>
                    </td>
                    <td className="px-4 py-2 text-xs text-slate-400">
                      {w.assignedProjectName || "Unassigned"}
                    </td>
                    <td className="px-4 py-2 text-right space-x-2">
                      <button
                        onClick={() => openEditForm(w)}
                        className="text-xs px-2 py-1 rounded-lg border border-slate-700 text-slate-200 hover:bg-slate-800"
                      >
                        Edit
                      </button>
                      <button
                        onClick={() => handleDelete(w)}
                        className="text-xs px-2 py-1 rounded-lg border border-red-800 text-red-300 hover:bg-red-900/50"
                      >
                        Delete
                      </button>
                    </td>
                  </tr>
                ))}
                {workers.length === 0 && !loading && (
                  <tr>
                    <td
                      colSpan={6}
                      className="px-4 py-6 text-center text-xs text-slate-500"
                    >
                      No workers yet. Click “New Worker” to create one.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </div>

        {/* Worker form + assignment */}
        <div>
          {formMode === "NONE" && (
            <div className="h-full flex items-center justify-center text-xs text-slate-500 border border-dashed border-slate-700 rounded-2xl">
              Select a worker to edit or click “New Worker”.
            </div>
          )}

          {formMode !== "NONE" && (
            <div className="space-y-3 bg-slate-900/80 border border-slate-800 rounded-2xl p-4">
              <div className="text-sm font-medium text-slate-100">
                {formMode === "CREATE" ? "Create worker" : "Edit worker"}
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-400 mb-1">
                  Full name
                </label>
                <input
                  className="w-full rounded-lg bg-slate-950 border border-slate-800 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-sky-500 focus:border-sky-500"
                  value={form.fullName}
                  onChange={(e) =>
                    setForm((f) => ({ ...f, fullName: e.target.value }))
                  }
                />
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-400 mb-1">
                  Phone
                </label>
                <input
                  className="w-full rounded-lg bg-slate-950 border border-slate-800 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-sky-500 focus:border-sky-500"
                  value={form.phoneNumber}
                  onChange={(e) =>
                    setForm((f) => ({ ...f, phoneNumber: e.target.value }))
                  }
                />
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-400 mb-1">
                  Worker type
                </label>
                <select
                  className="w-full rounded-lg bg-slate-950 border border-slate-800 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-sky-500 focus:border-sky-500"
                  value={form.workerType}
                  onChange={(e) => {
                    const selectedType = labourTypes.find(
                      (lt) => lt.typeCode === e.target.value
                    );
                    setForm((f) => ({
                      ...f,
                      workerType: e.target.value,
                      labourTypeId: selectedType?.id || 0,
                    }));
                  }}
                >
                  {labourTypes.length > 0 ? (
                    labourTypes.map((lt) => (
                      <option key={lt.id} value={lt.typeCode}>
                        {lt.displayName} ({lt.typeCode})
                      </option>
                    ))
                  ) : (
                    <>
                      <option value="MAISTRY">Maistry (Men)</option>
                      <option value="LABOUR">Labour (Women)</option>
                      <option value="PARADAKU">Paradaku (Helpers)</option>
                    </>
                  )}
                </select>
                {labourTypes.length > 0 && (
                  <p className="mt-1 text-[11px] text-slate-500">
                    Default salary: ₹
                    {labourTypes
                      .find((lt) => lt.id === form.labourTypeId)
                      ?.defaultPerDaySalary.toFixed(2) || "—"}
                  </p>
                )}
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-400 mb-1">
                  Per-day salary (optional)
                </label>
                <input
                  type="number"
                  className="w-full rounded-lg bg-slate-950 border border-slate-800 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-sky-500 focus:border-sky-500"
                  value={form.perDaySalary ?? ""}
                  onChange={(e) =>
                    setForm((f) => ({
                      ...f,
                      perDaySalary: e.target.value
                        ? Number(e.target.value)
                        : null,
                    }))
                  }
                />
                <p className="mt-1 text-[11px] text-slate-500">
                  Leave blank to use default per-day salary from labour type.
                </p>
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-400 mb-1">
                  Assign to project (optional)
                </label>
                <select
                  className="w-full rounded-lg bg-slate-950 border border-slate-800 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-sky-500 focus:border-sky-500"
                  value={assignProjectId ?? ""}
                  onChange={(e) =>
                    setAssignProjectId(
                      e.target.value ? Number(e.target.value) : null
                    )
                  }
                >
                  <option value="">Unassigned</option>
                  {projectsOptions.map((p) => (
                    <option key={p.id} value={p.id}>
                      {p.name}
                    </option>
                  ))}
                </select>
                <p className="mt-1 text-[11px] text-slate-500">
                  You can change this later to move worker to another project.
                </p>
              </div>

              <div className="flex justify-end gap-2 pt-2">
                <button
                  type="button"
                  onClick={() => {
                    setFormMode("NONE");
                    setSelected(null);
                    setAssignProjectId(null);
                  }}
                  className="px-3 py-2 text-xs rounded-lg border border-slate-700 text-slate-300 hover:bg-slate-800"
                >
                  Cancel
                </button>
                <button
                  type="button"
                  onClick={handleSave}
                  className="px-4 py-2 text-xs font-medium rounded-lg bg-sky-500 hover:bg-sky-400 text-slate-950"
                >
                  Save
                </button>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default WorkersPage;
