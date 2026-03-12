package com.labour.service.dto;

public class AttendanceResponseDto {

    private Long id;
    private Long workerId;
    private String workerName;
    private Long projectId;
    private String projectName;
    private String attendanceDate; // yyyy-MM-dd
    private String status;         // FULL_DAY / HALF_DAY
    private Double overtimeHours;
    private Double overtimeAmount;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getWorkerId() { return workerId; }
    public void setWorkerId(Long workerId) { this.workerId = workerId; }

    public String getWorkerName() { return workerName; }
    public void setWorkerName(String workerName) { this.workerName = workerName; }

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public String getAttendanceDate() { return attendanceDate; }
    public void setAttendanceDate(String attendanceDate) { this.attendanceDate = attendanceDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Double getOvertimeHours() { return overtimeHours; }
    public void setOvertimeHours(Double overtimeHours) { this.overtimeHours = overtimeHours; }

    public Double getOvertimeAmount() { return overtimeAmount; }
    public void setOvertimeAmount(Double overtimeAmount) { this.overtimeAmount = overtimeAmount; }
}
