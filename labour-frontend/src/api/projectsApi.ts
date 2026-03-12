import { axiosClient } from "./axiosClient";

export type ProjectStatus = "ACTIVE" | "INACTIVE" | "COMPLETED";

export interface Project {
  id: number;
  projectName: string;
  projectAddress: string;
  status: ProjectStatus;
  createdAt?: string;
  updatedAt?: string;
}

export interface ProjectRequest {
  projectName: string;
  projectAddress: string;
  status: ProjectStatus;
}

export const getProjects = () =>
  axiosClient.get<Project[]>("/labour/api/projects");

export const createProject = (payload: ProjectRequest) =>
  axiosClient.post<Project>("/labour/api/projects", payload);

export const updateProject = (id: number, payload: ProjectRequest) =>
  axiosClient.put<Project>(`/labour/api/projects/${id}`, payload);

export const deleteProject = (id: number) =>
  axiosClient.delete<void>(`/labour/api/projects/${id}`);
