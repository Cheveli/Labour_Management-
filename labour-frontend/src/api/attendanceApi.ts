import { axiosClient } from "./axiosClient";

export interface AttendanceRequestDto {
  workerId: number;
  projectId: number;
  attendanceDate: string; // yyyy-MM-dd
  status: "FULL_DAY" | "HALF_DAY";
  overtimeHours?: number | null;
  overtimeAmount?: number | null;
}

export interface AttendanceResponseDto {
  id: number;
  workerId: number;
  workerName: string;
  projectId: number;
  projectName: string;
  attendanceDate: string; // yyyy-MM-dd
  status: "FULL_DAY" | "HALF_DAY";
  overtimeHours?: number | null;
  overtimeAmount?: number | null;
}

export const markAttendance = (payload: AttendanceRequestDto) =>
  axiosClient.post<AttendanceResponseDto>(
    "/labour/api/attendance",
    payload
  );

export const getWorkerAttendance = (
  workerId: number,
  startDate: string,
  endDate: string
) =>
  axiosClient.get<AttendanceResponseDto[]>(
    `/labour/api/attendance/worker/${workerId}`,
    {
      params: { startDate, endDate },
    }
  );

export const getAttendanceForDateRange = (
  startDate: string,
  endDate: string
) =>
  axiosClient.get<AttendanceResponseDto[]>(
    "/labour/api/attendance/range",
    {
      params: { startDate, endDate },
    }
  );

