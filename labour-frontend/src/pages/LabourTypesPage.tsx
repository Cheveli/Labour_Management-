import { useEffect, useState } from "react";
import type {
  LabourTypeRequestDto,
  LabourTypeResponseDto,
} from "../api/labourTypesApi";
import {
  getLabourTypes,
  createLabourType,
  updateLabourType,
  deleteLabourType,
} from "../api/labourTypesApi";

type FormMode = "NONE" | "CREATE" | "EDIT";

const LabourTypesPage = () => {
  const [labourTypes, setLabourTypes] = useState<LabourTypeResponseDto[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [formMode, setFormMode] = useState<FormMode>("NONE");
  const [selected, setSelected] = useState<LabourTypeResponseDto | null>(null);

  const [form, setForm] = useState<LabourTypeRequestDto>({
    typeCode: "LABOUR",
    displayName: "",
    defaultPerDaySalary: 0,
  });

  const typeCodeOptions = [
    { value: "MAISTRY", label: "Maistry (Men)" },
    { value: "LABOUR", label: "Labour (Women)" },
    { value: "PARADAKU", label: "Paradaku (Helpers)" },
  ];

  const loadLabourTypes = async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await getLabourTypes();
      setLabourTypes(res.data);
    } catch (err: any) {
      const msg =
        err?.response?.data?.message ||
        err?.response?.data?.error ||
        err?.message ||
        "Failed to load labour types";
      setError(String(msg));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadLabourTypes();
  }, []);

  const openCreateForm = () => {
    setSelected(null);
    setForm({
      typeCode: "LABOUR",
      displayName: "",
      defaultPerDaySalary: 0,
    });
    setFormMode("CREATE");
  };

  const openEditForm = (lt: LabourTypeResponseDto) => {
    setSelected(lt);
    setForm({
      typeCode: lt.typeCode,
      displayName: lt.displayName,
      defaultPerDaySalary: lt.defaultPerDaySalary,
    });
    setFormMode("EDIT");
  };

  const handleSave = async () => {
    setError(null);
    if (!form.displayName.trim()) {
      setError("Display name is required");
      return;
    }
    if (form.defaultPerDaySalary <= 0) {
      setError("Default per-day salary must be greater than 0");
      return;
    }

    try {
      if (formMode === "CREATE") {
        const res = await createLabourType(form);
        setLabourTypes((prev) => [...prev, res.data]);
      } else if (formMode === "EDIT" && selected) {
        const res = await updateLabourType(selected.id, form);
        setLabourTypes((prev) =>
          prev.map((lt) => (lt.id === selected.id ? res.data : lt))
        );
      }
      setFormMode("NONE");
      setSelected(null);
    } catch (err: any) {
      const msg =
        err?.response?.data?.message ||
        err?.response?.data?.error ||
        err?.message ||
        "Failed to save labour type";
      setError(String(msg));
    }
  };

  const handleDelete = async (lt: LabourTypeResponseDto) => {
    if (
      !window.confirm(
        `Delete labour type "${lt.displayName}"? This will affect workers using this type.`
      )
    )
      return;
    try {
      await deleteLabourType(lt.id);
      setLabourTypes((prev) => prev.filter((x) => x.id !== lt.id));
    } catch (err: any) {
      const msg =
        err?.response?.data?.message ||
        err?.response?.data?.error ||
        err?.message ||
        "Failed to delete labour type";
      setError(String(msg));
    }
  };

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between gap-4">
        <div>
          <h1 className="text-xl font-semibold text-slate-50">
            Labour Types
          </h1>
          <p className="text-sm text-slate-400">
            Manage labour type settings and default per-day salaries.
          </p>
        </div>
        <button
          onClick={openCreateForm}
          className="px-4 py-2 rounded-lg bg-sky-500 hover:bg-sky-400 text-slate-950 text-sm font-medium"
        >
          + New Labour Type
        </button>
      </div>

      {error && (
        <div className="text-xs text-red-300 bg-red-900/40 border border-red-800 px-3 py-2 rounded-lg">
          {error}
        </div>
      )}

      <div className="grid lg:grid-cols-[2fr,1.2fr] gap-4">
        {/* Labour Types table */}
        <div className="rounded-2xl border border-slate-800 bg-slate-900/70 overflow-hidden">
          <div className="border-b border-slate-800 px-4 py-3 flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wide text-slate-400">
              All Labour Types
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
                    Type Code
                  </th>
                  <th className="px-4 py-2 text-left font-medium text-slate-400">
                    Display Name
                  </th>
                  <th className="px-4 py-2 text-left font-medium text-slate-400">
                    Default Salary/Day
                  </th>
                  <th className="px-4 py-2 text-right font-medium text-slate-400">
                    Actions
                  </th>
                </tr>
              </thead>
              <tbody>
                {labourTypes.map((lt) => (
                  <tr
                    key={lt.id}
                    className="border-t border-slate-800 hover:bg-slate-900/70"
                  >
                    <td className="px-4 py-2">
                      <span className="text-xs font-medium text-sky-300">
                        {lt.typeCode}
                      </span>
                    </td>
                    <td className="px-4 py-2">{lt.displayName}</td>
                    <td className="px-4 py-2">
                      <span className="text-xs">
                        ₹ {Number(lt.defaultPerDaySalary).toFixed(2)}
                      </span>
                    </td>
                    <td className="px-4 py-2 text-right space-x-2">
                      <button
                        onClick={() => openEditForm(lt)}
                        className="text-xs px-2 py-1 rounded-lg border border-slate-700 text-slate-200 hover:bg-slate-800"
                      >
                        Edit
                      </button>
                      <button
                        onClick={() => handleDelete(lt)}
                        className="text-xs px-2 py-1 rounded-lg border border-red-800 text-red-300 hover:bg-red-900/50"
                      >
                        Delete
                      </button>
                    </td>
                  </tr>
                ))}
                {labourTypes.length === 0 && !loading && (
                  <tr>
                    <td
                      colSpan={4}
                      className="px-4 py-6 text-center text-xs text-slate-500"
                    >
                      No labour types yet. Click "New Labour Type" to create
                      one.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </div>

        {/* Form */}
        <div>
          {formMode === "NONE" && (
            <div className="h-full flex items-center justify-center text-xs text-slate-500 border border-dashed border-slate-700 rounded-2xl">
              Select a labour type to edit or click "New Labour Type".
            </div>
          )}

          {formMode !== "NONE" && (
            <div className="space-y-3 bg-slate-900/80 border border-slate-800 rounded-2xl p-4">
              <div className="text-sm font-medium text-slate-100">
                {formMode === "CREATE"
                  ? "Create labour type"
                  : "Edit labour type"}
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-400 mb-1">
                  Type Code
                </label>
                <select
                  className="w-full rounded-lg bg-slate-950 border border-slate-800 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-sky-500 focus:border-sky-500"
                  value={form.typeCode}
                  onChange={(e) =>
                    setForm((f) => ({
                      ...f,
                      typeCode: e.target.value as
                        | "MAISTRY"
                        | "LABOUR"
                        | "PARADAKU",
                    }))
                  }
                  disabled={formMode === "EDIT"}
                >
                  {typeCodeOptions.map((opt) => (
                    <option key={opt.value} value={opt.value}>
                      {opt.label}
                    </option>
                  ))}
                </select>
                {formMode === "EDIT" && (
                  <p className="mt-1 text-[11px] text-slate-500">
                    Type code cannot be changed after creation.
                  </p>
                )}
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-400 mb-1">
                  Display Name
                </label>
                <input
                  className="w-full rounded-lg bg-slate-950 border border-slate-800 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-sky-500 focus:border-sky-500"
                  value={form.displayName}
                  onChange={(e) =>
                    setForm((f) => ({ ...f, displayName: e.target.value }))
                  }
                  placeholder="e.g., Women Labour"
                />
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-400 mb-1">
                  Default Per-Day Salary (₹)
                </label>
                <input
                  type="number"
                  step="0.01"
                  min="0"
                  className="w-full rounded-lg bg-slate-950 border border-slate-800 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-sky-500 focus:border-sky-500"
                  value={form.defaultPerDaySalary}
                  onChange={(e) =>
                    setForm((f) => ({
                      ...f,
                      defaultPerDaySalary: Number(e.target.value),
                    }))
                  }
                />
                <p className="mt-1 text-[11px] text-slate-500">
                  This will be used as default when creating workers of this
                  type.
                </p>
              </div>

              <div className="flex justify-end gap-2 pt-2">
                <button
                  type="button"
                  onClick={() => {
                    setFormMode("NONE");
                    setSelected(null);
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

export default LabourTypesPage;

