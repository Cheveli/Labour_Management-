import { axiosClient } from "./axiosClient";

export interface WorkerResponseDto {
  id: number;
  fullName: string;
  phoneNumber: string;
  workerType: string;       // "MAISTRY" | "LABOUR" | "PARADAKU"
  workerTypeCode?: string;  // optional, if you map it
  perDaySalary: number | null;
  assignedProjectName?: string | null;
  projectStatus?: string | null;
}

export interface WorkerCreateUpdateRequestDto {
  fullName: string;
  phoneNumber: string;
  workerType: string;       // MAISTRY / LABOUR / PARADAKU
  labourTypeId: number;     // assuming your DTO has this; adjust if needed
  perDaySalary?: number | null; // optional, backend can set default if null
}

export interface WorkerAssignRequestDto {
  workerId: number;
  projectId: number;
}

export const getWorkers = () =>
  axiosClient.get<WorkerResponseDto[]>("/labour/api/workers");

export const createWorker = (payload: WorkerCreateUpdateRequestDto) =>
  axiosClient.post<WorkerResponseDto>("/labour/api/workers", payload);

export const updateWorker = (id: number, payload: WorkerCreateUpdateRequestDto) =>
  axiosClient.put<WorkerResponseDto>(`/labour/api/workers/${id}`, payload);

export const deleteWorker = (id: number) =>
  axiosClient.delete<void>(`/labour/api/workers/${id}`);

export const assignWorkerToProject = (payload: WorkerAssignRequestDto) =>
  axiosClient.post<WorkerResponseDto>("/labour/api/workers/assign", payload);
