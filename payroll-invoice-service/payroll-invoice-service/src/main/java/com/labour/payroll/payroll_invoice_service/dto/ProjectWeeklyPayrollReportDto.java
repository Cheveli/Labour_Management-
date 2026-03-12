package com.labour.payroll.payroll_invoice_service.dto;

import java.util.List;

public class ProjectWeeklyPayrollReportDto {

    private Long projectId;
    private String projectName;
    private String weekNumber;        // "Week 1"
    private String weekDuration;      // "Dec 8 - Dec 14"
    private String weekStartDate;     // "2025-12-08"
    private String weekEndDate;       // "2025-12-14"
    private List<WorkerWeeklyRowDto> workerRows;
    private Double projectWeeklyTotal;

    // Getters & Setters
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public String getWeekNumber() { return weekNumber; }
    public void setWeekNumber(String weekNumber) { this.weekNumber = weekNumber; }

    public String getWeekDuration() { return weekDuration; }
    public void setWeekDuration(String weekDuration) { this.weekDuration = weekDuration; }

    public String getWeekStartDate() { return weekStartDate; }
    public void setWeekStartDate(String weekStartDate) { this.weekStartDate = weekStartDate; }

    public String getWeekEndDate() { return weekEndDate; }
    public void setWeekEndDate(String weekEndDate) { this.weekEndDate = weekEndDate; }

    public List<WorkerWeeklyRowDto> getWorkerRows() { return workerRows; }
    public void setWorkerRows(List<WorkerWeeklyRowDto> workerRows) { this.workerRows = workerRows; }

    public Double getProjectWeeklyTotal() { return projectWeeklyTotal; }
    public void setProjectWeeklyTotal(Double projectWeeklyTotal) { this.projectWeeklyTotal = projectWeeklyTotal; }
}
