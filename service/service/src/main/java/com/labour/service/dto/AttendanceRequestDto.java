package com.labour.service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

public class AttendanceRequestDto {

    @NotNull(message = "Worker ID is required")
    private Long workerId;

    @NotNull(message = "Project ID is required")
    private Long projectId;

    @NotBlank(message = "Attendance date is required")
    private String attendanceDate; // format: yyyy-MM-dd

    @NotBlank(message = "Status is required")
    private String status; // FULL_DAY, HALF_DAY

    private Double overtimeHours;   // optional
    private Double overtimeAmount;  // optional

    public Long getWorkerId() { return workerId; }
    public void setWorkerId(Long workerId) { this.workerId = workerId; }

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public String getAttendanceDate() { return attendanceDate; }
    public void setAttendanceDate(String attendanceDate) { this.attendanceDate = attendanceDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Double getOvertimeHours() { return overtimeHours; }
    public void setOvertimeHours(Double overtimeHours) { this.overtimeHours = overtimeHours; }

    public Double getOvertimeAmount() { return overtimeAmount; }
    public void setOvertimeAmount(Double overtimeAmount) { this.overtimeAmount = overtimeAmount; }
}
