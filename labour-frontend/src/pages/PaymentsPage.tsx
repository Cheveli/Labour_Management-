import { useEffect, useState } from "react";
import type {
  PaymentRequestDto,
  PaymentResponseDto,
  UpdatePaymentStatusRequestDto,
  ProjectWeeklyPayrollReportDto,
} from "../api/paymentsApi";
import {
  previewPayment,
  createPayment,
  getPayment,
  markPaymentAsPaid,
  downloadInvoicePdf,
  getWeeklyProjectReport,
  downloadWeeklyProjectReportPdf,
} from "../api/paymentsApi";
import { getProjects } from "../api/projectsApi";
import { getWorkers } from "../api/workersApi";
import type { Project } from "../api/projectsApi";
import type { WorkerResponseDto } from "../api/workersApi";

type PaymentMode = "INDIVIDUAL" | "WEEKLY_REPORT";

const PaymentsPage = () => {
  const [mode, setMode] = useState<PaymentMode>("INDIVIDUAL");
  const [projects, setProjects] = useState<Project[]>([]);
  const [workers, setWorkers] = useState<WorkerResponseDto[]>([]);
  const [selectedProjectId, setSelectedProjectId] = useState<number | null>(
    null
  );
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  // Individual Payment State
  const [paymentForm, setPaymentForm] = useState<PaymentRequestDto>({
    workerId: 0,
    startDate: new Date(Date.now() - 7 * 24 * 60 * 60 * 1000)
      .toISOString()
      .split("T")[0],
    endDate: new Date().toISOString().split("T")[0],
    absentDates: [],
  });
  const [previewData, setPreviewData] =
    useState<PaymentResponseDto | null>(null);
  const [createdPaymentId, setCreatedPaymentId] = useState<number | null>(
    null
  );

  // Weekly Report State
  const [weeklyReportForm, setWeeklyReportForm] = useState({
    projectId: 0,
    weekStartDate: getWeekStartDate(new Date()),
  });
  const [weeklyReport, setWeeklyReport] =
    useState<ProjectWeeklyPayrollReportDto | null>(null);

  // Payment Status Update
  const [statusUpdateForm, setStatusUpdateForm] =
    useState<UpdatePaymentStatusRequestDto>({
      mode: "CASH",
      remarks: null,
    });

  function getWeekStartDate(date: Date): string {
    const d = new Date(date);
    const day = d.getDay();
    const diff = d.getDate() - day; // Sunday = 0
    const weekStart = new Date(d.setDate(diff));
    return weekStart.toISOString().split("T")[0];
  }

  const loadProjects = async () => {
    try {
      const res = await getProjects();
      setProjects(res.data);
    } catch (err) {
      console.error("Failed to load projects", err);
    }
  };

  const loadWorkers = async () => {
    try {
      const res = await getWorkers();
      setWorkers(res.data);
    } catch (err) {
      console.error("Failed to load workers", err);
    }
  };

  useEffect(() => {
    loadProjects();
    loadWorkers();
  }, []);

  useEffect(() => {
    if (selectedProjectId) {
      // Filter workers by project if needed
      // For now, show all workers
    }
  }, [selectedProjectId]);

  const handlePreviewPayment = async () => {
    if (!paymentForm.workerId || !paymentForm.startDate || !paymentForm.endDate) {
      setError("Please fill all required fields");
      return;
    }

    setLoading(true);
    setError(null);
    setSuccess(null);
    try {
      const res = await previewPayment(paymentForm);
      setPreviewData(res.data);
    } catch (err: any) {
      const msg =
        err?.response?.data?.message ||
        err?.response?.data?.error ||
        err?.message ||
        "Failed to preview payment";
      setError(String(msg));
    } finally {
      setLoading(false);
    }
  };

  const handleCreatePayment = async () => {
    if (!previewData) {
      setError("Please preview payment first");
      return;
    }

    setLoading(true);
    setError(null);
    setSuccess(null);
    try {
      const res = await createPayment(paymentForm);
      setCreatedPaymentId(res.data.paymentId || null);
      setSuccess("Payment created successfully!");
      setPreviewData(null);
      setPaymentForm({
        workerId: 0,
        startDate: new Date(Date.now() - 7 * 24 * 60 * 60 * 1000)
          .toISOString()
          .split("T")[0],
        endDate: new Date().toISOString().split("T")[0],
        absentDates: [],
      });
    } catch (err: any) {
      const msg =
        err?.response?.data?.message ||
        err?.response?.data?.error ||
        err?.message ||
        "Failed to create payment";
      setError(String(msg));
    } finally {
      setLoading(false);
    }
  };

  const handleDownloadInvoice = async (paymentId: number) => {
    try {
      const res = await downloadInvoicePdf(paymentId);
      const url = window.URL.createObjectURL(new Blob([res.data]));
      const link = document.createElement("a");
      link.href = url;
      link.setAttribute("download", `invoice-${paymentId}.pdf`);
      document.body.appendChild(link);
      link.click();
      link.remove();
    } catch (err: any) {
      setError("Failed to download invoice");
    }
  };

  const handleMarkAsPaid = async (paymentId: number) => {
    setLoading(true);
    setError(null);
    try {
      await markPaymentAsPaid(paymentId, statusUpdateForm);
      setSuccess("Payment marked as paid!");
      if (createdPaymentId === paymentId) {
        setCreatedPaymentId(null);
      }
    } catch (err: any) {
      const msg =
        err?.response?.data?.message ||
        err?.response?.data?.error ||
        err?.message ||
        "Failed to update payment status";
      setError(String(msg));
    } finally {
      setLoading(false);
    }
  };

  const handleGetWeeklyReport = async () => {
    if (!weeklyReportForm.projectId || !weeklyReportForm.weekStartDate) {
      setError("Please select project and week start date");
      return;
    }

    setLoading(true);
    setError(null);
    try {
      const res = await getWeeklyProjectReport(
        weeklyReportForm.projectId,
        weeklyReportForm.weekStartDate
      );
      setWeeklyReport(res.data);
    } catch (err: any) {
      const msg =
        err?.response?.data?.message ||
        err?.response?.data?.error ||
        err?.message ||
        "Failed to load weekly report";
      setError(String(msg));
    } finally {
      setLoading(false);
    }
  };

  const handleDownloadWeeklyReportPdf = async () => {
    if (!weeklyReportForm.projectId || !weeklyReportForm.weekStartDate) {
      setError("Please select project and week start date");
      return;
    }

    try {
      const res = await downloadWeeklyProjectReportPdf(
        weeklyReportForm.projectId,
        weeklyReportForm.weekStartDate
      );
      const url = window.URL.createObjectURL(new Blob([res.data]));
      const link = document.createElement("a");
      link.href = url;
      link.setAttribute(
        "download",
        `project-${weeklyReportForm.projectId}-week-${weeklyReportForm.weekStartDate}.pdf`
      );
      document.body.appendChild(link);
      link.click();
      link.remove();
    } catch (err: any) {
      setError("Failed to download weekly report");
    }
  };

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between gap-4">
        <div>
          <h1 className="text-xl font-semibold text-slate-50">Payments</h1>
          <p className="text-sm text-slate-400">
            Create payments, preview calculations, and generate reports.
          </p>
        </div>
        <div className="flex gap-2">
          <button
            onClick={() => setMode("INDIVIDUAL")}
            className={`px-4 py-2 rounded-lg text-sm font-medium ${
              mode === "INDIVIDUAL"
                ? "bg-sky-500 text-slate-950"
                : "bg-slate-800 text-slate-300 hover:bg-slate-700"
            }`}
          >
            Individual Payment
          </button>
          <button
            onClick={() => setMode("WEEKLY_REPORT")}
            className={`px-4 py-2 rounded-lg text-sm font-medium ${
              mode === "WEEKLY_REPORT"
                ? "bg-sky-500 text-slate-950"
                : "bg-slate-800 text-slate-300 hover:bg-slate-700"
            }`}
          >
            Weekly Report
          </button>
        </div>
      </div>

      {error && (
        <div className="text-xs text-red-300 bg-red-900/40 border border-red-800 px-3 py-2 rounded-lg">
          {error}
        </div>
      )}

      {success && (
        <div className="text-xs text-emerald-300 bg-emerald-900/40 border border-emerald-800 px-3 py-2 rounded-lg">
          {success}
        </div>
      )}

      {mode === "INDIVIDUAL" && (
        <div className="grid lg:grid-cols-[1.2fr,2fr] gap-4">
          {/* Payment Form */}
          <div className="space-y-4">
            <div className="rounded-2xl border border-slate-800 bg-slate-900/70 p-4">
              <div className="text-sm font-medium text-slate-100 mb-4">
                Create Payment
              </div>

              <div className="space-y-3">
                <div>
                  <label className="block text-xs font-medium text-slate-400 mb-1">
                    Worker
                  </label>
                  <select
                    className="w-full rounded-lg bg-slate-950 border border-slate-800 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-sky-500"
                    value={paymentForm.workerId}
                    onChange={(e) =>
                      setPaymentForm((f) => ({
                        ...f,
                        workerId: Number(e.target.value),
                      }))
                    }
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
                    Start Date
                  </label>
                  <input
                    type="date"
                    className="w-full rounded-lg bg-slate-950 border border-slate-800 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-sky-500"
                    value={paymentForm.startDate}
                    onChange={(e) =>
                      setPaymentForm((f) => ({
                        ...f,
                        startDate: e.target.value,
                      }))
                    }
                  />
                </div>

                <div>
                  <label className="block text-xs font-medium text-slate-400 mb-1">
                    End Date
                  </label>
                  <input
                    type="date"
                    className="w-full rounded-lg bg-slate-950 border border-slate-800 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-sky-500"
                    value={paymentForm.endDate}
                    onChange={(e) =>
                      setPaymentForm((f) => ({
                        ...f,
                        endDate: e.target.value,
                      }))
                    }
                  />
                </div>

                <div className="flex gap-2">
                  <button
                    onClick={handlePreviewPayment}
                    disabled={loading}
                    className="flex-1 px-4 py-2 rounded-lg bg-sky-500 hover:bg-sky-400 text-slate-950 text-sm font-medium disabled:opacity-50"
                  >
                    {loading ? "Loading..." : "Preview"}
                  </button>
                </div>
              </div>
            </div>

            {createdPaymentId && (
              <div className="rounded-2xl border border-slate-800 bg-slate-900/70 p-4">
                <div className="text-sm font-medium text-slate-100 mb-4">
                  Payment Created
                </div>
                <div className="space-y-3">
                  <div>
                    <label className="block text-xs font-medium text-slate-400 mb-1">
                      Payment Mode
                    </label>
                    <select
                      className="w-full rounded-lg bg-slate-950 border border-slate-800 px-3 py-2 text-sm"
                      value={statusUpdateForm.mode}
                      onChange={(e) =>
                        setStatusUpdateForm((f) => ({
                          ...f,
                          mode: e.target.value as "CASH" | "ONLINE",
                        }))
                      }
                    >
                      <option value="CASH">Cash</option>
                      <option value="ONLINE">Online</option>
                    </select>
                  </div>
                  <div>
                    <label className="block text-xs font-medium text-slate-400 mb-1">
                      Remarks (optional)
                    </label>
                    <input
                      type="text"
                      className="w-full rounded-lg bg-slate-950 border border-slate-800 px-3 py-2 text-sm"
                      value={statusUpdateForm.remarks || ""}
                      onChange={(e) =>
                        setStatusUpdateForm((f) => ({
                          ...f,
                          remarks: e.target.value || null,
                        }))
                      }
                    />
                  </div>
                  <div className="flex gap-2">
                    <button
                      onClick={() => handleMarkAsPaid(createdPaymentId)}
                      className="flex-1 px-4 py-2 rounded-lg bg-emerald-500 hover:bg-emerald-400 text-slate-950 text-sm font-medium"
                    >
                      Mark as Paid
                    </button>
                    <button
                      onClick={() => handleDownloadInvoice(createdPaymentId)}
                      className="flex-1 px-4 py-2 rounded-lg bg-sky-500 hover:bg-sky-400 text-slate-950 text-sm font-medium"
                    >
                      Download PDF
                    </button>
                  </div>
                </div>
              </div>
            )}
          </div>

          {/* Preview */}
          <div className="rounded-2xl border border-slate-800 bg-slate-900/70 p-4">
            <div className="text-sm font-medium text-slate-100 mb-4">
              Payment Preview
            </div>

            {previewData ? (
              <div className="space-y-4">
                <div className="grid grid-cols-2 gap-4 text-sm">
                  <div>
                    <div className="text-xs text-slate-400">Worker</div>
                    <div className="text-slate-100">{previewData.workerName}</div>
                  </div>
                  <div>
                    <div className="text-xs text-slate-400">Period</div>
                    <div className="text-slate-100">
                      {previewData.startDate} to {previewData.endDate}
                    </div>
                  </div>
                  <div>
                    <div className="text-xs text-slate-400">Per Day Salary</div>
                    <div className="text-slate-100">
                      ₹ {previewData.perDaySalary.toFixed(2)}
                    </div>
                  </div>
                  <div>
                    <div className="text-xs text-slate-400">Total Days</div>
                    <div className="text-slate-100">
                      {previewData.totalDays.toFixed(1)}
                    </div>
                  </div>
                  <div>
                    <div className="text-xs text-slate-400">Overtime</div>
                    <div className="text-slate-100">
                      ₹ {previewData.totalOvertimeAmount.toFixed(2)}
                    </div>
                  </div>
                  <div>
                    <div className="text-xs text-slate-400">Total Payable</div>
                    <div className="text-lg font-semibold text-sky-300">
                      ₹ {previewData.totalPayable.toFixed(2)}
                    </div>
                  </div>
                </div>

                {previewData.dailyDetails && previewData.dailyDetails.length > 0 && (
                  <div>
                    <div className="text-xs font-medium text-slate-400 mb-2">
                      Daily Details
                    </div>
                    <div className="max-h-64 overflow-auto">
                      <table className="min-w-full text-xs">
                        <thead className="bg-slate-900">
                          <tr>
                            <th className="px-2 py-1 text-left text-slate-400">
                              Date
                            </th>
                            <th className="px-2 py-1 text-left text-slate-400">
                              Project
                            </th>
                            <th className="px-2 py-1 text-left text-slate-400">
                              Status
                            </th>
                            <th className="px-2 py-1 text-right text-slate-400">
                              Amount
                            </th>
                          </tr>
                        </thead>
                        <tbody>
                          {previewData.dailyDetails.map((detail, idx) => (
                            <tr
                              key={idx}
                              className="border-t border-slate-800"
                            >
                              <td className="px-2 py-1 text-slate-300">
                                {detail.attendanceDate}
                              </td>
                              <td className="px-2 py-1 text-slate-400">
                                {detail.projectName}
                              </td>
                              <td className="px-2 py-1">
                                <span
                                  className={`px-1.5 py-0.5 rounded text-[10px] ${
                                    detail.status === "FULL_DAY"
                                      ? "bg-emerald-500/20 text-emerald-300"
                                      : detail.status === "HALF_DAY"
                                      ? "bg-amber-500/20 text-amber-300"
                                      : "bg-red-500/20 text-red-300"
                                  }`}
                                >
                                  {detail.status}
                                </span>
                              </td>
                              <td className="px-2 py-1 text-right text-slate-300">
                                ₹ {detail.totalForDay.toFixed(2)}
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  </div>
                )}

                <button
                  onClick={handleCreatePayment}
                  disabled={loading}
                  className="w-full px-4 py-2 rounded-lg bg-emerald-500 hover:bg-emerald-400 text-slate-950 text-sm font-medium disabled:opacity-50"
                >
                  {loading ? "Creating..." : "Create Payment"}
                </button>
              </div>
            ) : (
              <div className="text-xs text-slate-500 text-center py-8">
                Fill the form and click "Preview" to see payment details.
              </div>
            )}
          </div>
        </div>
      )}

      {mode === "WEEKLY_REPORT" && (
        <div className="space-y-4">
          <div className="rounded-2xl border border-slate-800 bg-slate-900/70 p-4">
            <div className="text-sm font-medium text-slate-100 mb-4">
              Project Weekly Payroll Report
            </div>

            <div className="grid grid-cols-2 gap-4 mb-4">
              <div>
                <label className="block text-xs font-medium text-slate-400 mb-1">
                  Project
                </label>
                <select
                  className="w-full rounded-lg bg-slate-950 border border-slate-800 px-3 py-2 text-sm"
                  value={weeklyReportForm.projectId}
                  onChange={(e) =>
                    setWeeklyReportForm((f) => ({
                      ...f,
                      projectId: Number(e.target.value),
                    }))
                  }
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
                  Week Start Date (Sunday)
                </label>
                <input
                  type="date"
                  className="w-full rounded-lg bg-slate-950 border border-slate-800 px-3 py-2 text-sm"
                  value={weeklyReportForm.weekStartDate}
                  onChange={(e) =>
                    setWeeklyReportForm((f) => ({
                      ...f,
                      weekStartDate: e.target.value,
                    }))
                  }
                />
              </div>
            </div>

            <div className="flex gap-2">
              <button
                onClick={handleGetWeeklyReport}
                disabled={loading}
                className="px-4 py-2 rounded-lg bg-sky-500 hover:bg-sky-400 text-slate-950 text-sm font-medium disabled:opacity-50"
              >
                {loading ? "Loading..." : "Generate Report"}
              </button>
              {weeklyReport && (
                <button
                  onClick={handleDownloadWeeklyReportPdf}
                  className="px-4 py-2 rounded-lg bg-emerald-500 hover:bg-emerald-400 text-slate-950 text-sm font-medium"
                >
                  Download PDF
                </button>
              )}
            </div>
          </div>

          {weeklyReport && (
            <div className="rounded-2xl border border-slate-800 bg-slate-900/70 p-4">
              <div className="mb-4">
                <div className="text-sm font-medium text-slate-100">
                  {weeklyReport.projectName} - {weeklyReport.weekNumber}
                </div>
                <div className="text-xs text-slate-400">
                  {weeklyReport.weekDuration}
                </div>
              </div>

              <div className="max-h-96 overflow-auto">
                <table className="min-w-full text-xs">
                  <thead className="bg-slate-900 sticky top-0">
                    <tr>
                      <th className="px-3 py-2 text-left text-slate-400">
                        Worker
                      </th>
                      <th className="px-2 py-2 text-right text-slate-400">
                        Sun
                      </th>
                      <th className="px-2 py-2 text-right text-slate-400">
                        Mon
                      </th>
                      <th className="px-2 py-2 text-right text-slate-400">
                        Tue
                      </th>
                      <th className="px-2 py-2 text-right text-slate-400">
                        Wed
                      </th>
                      <th className="px-2 py-2 text-right text-slate-400">
                        Thu
                      </th>
                      <th className="px-2 py-2 text-right text-slate-400">
                        Fri
                      </th>
                      <th className="px-2 py-2 text-right text-slate-400">
                        Sat
                      </th>
                      <th className="px-3 py-2 text-right text-slate-400 font-medium">
                        Total
                      </th>
                    </tr>
                  </thead>
                  <tbody>
                    {weeklyReport.workerRows.map((row) => (
                      <tr
                        key={row.workerId}
                        className="border-t border-slate-800"
                      >
                        <td className="px-3 py-2 text-slate-100">
                          {row.workerName}
                        </td>
                        <td className="px-2 py-2 text-right text-slate-300">
                          {row.sunday ? `₹${row.sunday.toFixed(2)}` : "—"}
                        </td>
                        <td className="px-2 py-2 text-right text-slate-300">
                          {row.monday ? `₹${row.monday.toFixed(2)}` : "—"}
                        </td>
                        <td className="px-2 py-2 text-right text-slate-300">
                          {row.tuesday ? `₹${row.tuesday.toFixed(2)}` : "—"}
                        </td>
                        <td className="px-2 py-2 text-right text-slate-300">
                          {row.wednesday ? `₹${row.wednesday.toFixed(2)}` : "—"}
                        </td>
                        <td className="px-2 py-2 text-right text-slate-300">
                          {row.thursday ? `₹${row.thursday.toFixed(2)}` : "—"}
                        </td>
                        <td className="px-2 py-2 text-right text-slate-300">
                          {row.friday ? `₹${row.friday.toFixed(2)}` : "—"}
                        </td>
                        <td className="px-2 py-2 text-right text-slate-300">
                          {row.saturday ? `₹${row.saturday.toFixed(2)}` : "—"}
                        </td>
                        <td className="px-3 py-2 text-right font-medium text-sky-300">
                          ₹{row.weeklyTotal.toFixed(2)}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                  <tfoot className="bg-slate-900">
                    <tr>
                      <td
                        colSpan={8}
                        className="px-3 py-2 text-right font-medium text-slate-400"
                      >
                        Project Weekly Total:
                      </td>
                      <td className="px-3 py-2 text-right font-semibold text-lg text-emerald-300">
                        ₹{weeklyReport.projectWeeklyTotal.toFixed(2)}
                      </td>
                    </tr>
                  </tfoot>
                </table>
              </div>
            </div>
          )}
        </div>
      )}
    </div>
  );
};

export default PaymentsPage;
