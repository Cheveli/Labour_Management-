import { axiosClient } from "./axiosClient";

export interface LabourTypeRequestDto {
  typeCode: "MAISTRY" | "LABOUR" | "PARADAKU";
  displayName: string;
  defaultPerDaySalary: number;
}

export interface LabourTypeResponseDto {
  id: number;
  typeCode: "MAISTRY" | "LABOUR" | "PARADAKU";
  displayName: string;
  defaultPerDaySalary: number;
}

export const getLabourTypes = () =>
  axiosClient.get<LabourTypeResponseDto[]>("/labour/api/labour-types");

export const getLabourTypeById = (id: number) =>
  axiosClient.get<LabourTypeResponseDto>(`/labour/api/labour-types/${id}`);

export const createLabourType = (payload: LabourTypeRequestDto) =>
  axiosClient.post<LabourTypeResponseDto>(
    "/labour/api/labour-types",
    payload
  );

export const updateLabourType = (
  id: number,
  payload: LabourTypeRequestDto
) =>
  axiosClient.put<LabourTypeResponseDto>(
    `/labour/api/labour-types/${id}`,
    payload
  );

export const deleteLabourType = (id: number) =>
  axiosClient.delete<void>(`/labour/api/labour-types/${id}`);

