import { axiosClient } from "./axiosClient";

export interface DailyPaymentDetailDto {
  attendanceDate: string; // yyyy-MM-dd
  projectId: number;
  projectName: string;
  status: "FULL_DAY" | "HALF_DAY" | "ABSENT";
  dayAmount: number;
  overtimeAmount?: number | null;
  totalForDay: number;
}

export interface PaymentRequestDto {
  workerId: number;
  startDate: string; // yyyy-MM-dd
  endDate: string; // yyyy-MM-dd
  absentDates?: string[]; // optional list of dates to mark as absent
}

export interface PaymentResponseDto {
  paymentId?: number;
  workerId: number;
  workerName: string;
  startDate: string;
  endDate: string;
  perDaySalary: number;
  totalDays: number;
  totalOvertimeAmount: number;
  totalPayable: number;
  dailyDetails: DailyPaymentDetailDto[];
}

export interface UpdatePaymentStatusRequestDto {
  mode: "CASH" | "ONLINE";
  remarks?: string | null;
}

export interface WorkerWeeklyRowDto {
  workerId: number;
  workerName: string;
  phoneNumber: string;
  sunday?: number | null;
  monday?: number | null;
  tuesday?: number | null;
  wednesday?: number | null;
  thursday?: number | null;
  friday?: number | null;
  saturday?: number | null;
  weeklyTotal: number;
}

export interface ProjectWeeklyPayrollReportDto {
  projectId: number;
  projectName: string;
  weekNumber: string; // "Week 1"
  weekDuration: string; // "Dec 8 - Dec 14"
  weekStartDate: string; // "2025-12-08"
  weekEndDate: string; // "2025-12-14"
  workerRows: WorkerWeeklyRowDto[];
  projectWeeklyTotal: number;
}

export const previewPayment = (payload: PaymentRequestDto) =>
  axiosClient.post<PaymentResponseDto>(
    "/payroll/api/payroll/preview",
    payload
  );

export const createPayment = (payload: PaymentRequestDto) =>
  axiosClient.post<PaymentResponseDto>(
    "/payroll/api/payroll/create",
    payload
  );

export const getPayment = (paymentId: number) =>
  axiosClient.get<PaymentResponseDto>(
    `/payroll/api/payroll/${paymentId}`
  );

export const markPaymentAsPaid = (
  paymentId: number,
  payload: UpdatePaymentStatusRequestDto
) =>
  axiosClient.put<PaymentResponseDto>(
    `/payroll/api/payroll/${paymentId}/mark-paid`,
    payload
  );

export const downloadInvoicePdf = (paymentId: number) =>
  axiosClient.get(`/payroll/api/payroll/${paymentId}/pdf`, {
    responseType: "blob",
  });

export const getWeeklyProjectReport = (
  projectId: number,
  weekStartDate: string
) =>
  axiosClient.get<ProjectWeeklyPayrollReportDto>(
    `/payroll/api/payroll/project-weekly/${projectId}/${weekStartDate}`
  );

export const downloadWeeklyProjectReportPdf = (
  projectId: number,
  weekStartDate: string
) =>
  axiosClient.get(
    `/payroll/api/payroll/project-weekly/${projectId}/${weekStartDate}/pdf`,
    { responseType: "blob" }
  );
