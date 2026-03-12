package com.labour.service.dto;

import jakarta.validation.constraints.NotNull;

public class WorkerAssignRequestDto {
    
    @NotNull(message = "Worker ID is required")
    private Long workerId;
    
    @NotNull(message = "Project ID is required")
    private Long projectId;

    public Long getWorkerId() { return workerId; }
    public void setWorkerId(Long workerId) { this.workerId = workerId; }
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
}
