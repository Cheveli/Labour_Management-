import type { FormEvent } from "react";
import { useState } from "react";
import type { Project, ProjectRequest, ProjectStatus } from "../api/projectsApi";


type Props = {
  initial?: Project | null;
  onSubmit: (payload: ProjectRequest) => Promise<void>;
  onCancel?: () => void;
};

const statuses: ProjectStatus[] = ["ACTIVE", "INACTIVE", "COMPLETED"];

const ProjectForm = ({ initial, onSubmit, onCancel }: Props) => {
  const [projectName, setProjectName] = useState(initial?.projectName ?? "");
  const [projectAddress, setProjectAddress] = useState(
    initial?.projectAddress ?? ""
  );
  const [status, setStatus] = useState<ProjectStatus>(
    initial?.status ?? "ACTIVE"
  );
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);
    if (!projectName.trim() || !projectAddress.trim()) {
      setError("Name and address are required");
      return;
    }
    try {
      setLoading(true);
      await onSubmit({
        projectName: projectName.trim(),
        projectAddress: projectAddress.trim(),
        status,
      });
    } catch (err: any) {
      setError(err?.response?.data || "Failed to save project");
    } finally {
      setLoading(false);
    }
  };

  return (
    <form
      onSubmit={handleSubmit}
      className="space-y-4 bg-slate-900/80 border border-slate-800 rounded-2xl p-4"
    >
      <div>
        <label className="block text-xs font-medium text-slate-400 mb-1">
          Project Name
        </label>
        <input
          className="w-full rounded-lg bg-slate-950 border border-slate-800 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-sky-500 focus:border-sky-500"
          value={projectName}
          onChange={(e) => setProjectName(e.target.value)}
          placeholder="Eg. Gachibowli Tower"
        />
      </div>

      <div>
        <label className="block text-xs font-medium text-slate-400 mb-1">
          Project Address
        </label>
        <textarea
          className="w-full rounded-lg bg-slate-950 border border-slate-800 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-sky-500 focus:border-sky-500 min-h-[70px]"
          value={projectAddress}
          onChange={(e) => setProjectAddress(e.target.value)}
          placeholder="Site location, city, etc."
        />
      </div>

      <div>
        <label className="block text-xs font-medium text-slate-400 mb-1">
          Status
        </label>
        <select
          className="w-full rounded-lg bg-slate-950 border border-slate-800 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-sky-500 focus:border-sky-500"
          value={status}
          onChange={(e) => setStatus(e.target.value as ProjectStatus)}
        >
          {statuses.map((s) => (
            <option key={s} value={s}>
              {s}
            </option>
          ))}
        </select>
      </div>

      {error && (
        <div className="text-xs text-red-400 bg-red-950/40 border border-red-900 px-3 py-2 rounded-lg">
          {error}
        </div>
      )}

      <div className="flex justify-end gap-2">
        {onCancel && (
          <button
            type="button"
            onClick={onCancel}
            className="px-3 py-2 text-xs rounded-lg border border-slate-700 text-slate-300 hover:bg-slate-800"
          >
            Cancel
          </button>
        )}
        <button
          type="submit"
          disabled={loading}
          className="px-4 py-2 text-xs font-medium rounded-lg bg-sky-500 hover:bg-sky-400 text-slate-950 disabled:opacity-50"
        >
          {loading ? "Saving..." : initial ? "Update Project" : "Create Project"}
        </button>
      </div>
    </form>
  );
};

export default ProjectForm;
