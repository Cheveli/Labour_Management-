package com.labour.payroll.payroll_invoice_service.dto;

public class DailyPaymentDetailDto {

    private String attendanceDate;   // yyyy-MM-dd
    private Long projectId;
    private String projectName;
    private String status;           // FULL_DAY / HALF_DAY / ABSENT
    private Double dayAmount;        // perDaySalary * factor
    private Double overtimeAmount;   // from attendance
    private Double totalForDay;      // dayAmount + overtimeAmount

    public String getAttendanceDate() {
        return attendanceDate;
    }

    public void setAttendanceDate(String attendanceDate) {
        this.attendanceDate = attendanceDate;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double getDayAmount() {
        return dayAmount;
    }

    public void setDayAmount(Double dayAmount) {
        this.dayAmount = dayAmount;
    }

    public Double getOvertimeAmount() {
        return overtimeAmount;
    }

    public void setOvertimeAmount(Double overtimeAmount) {
        this.overtimeAmount = overtimeAmount;
    }

    public Double getTotalForDay() {
        return totalForDay;
    }

    public void setTotalForDay(Double totalForDay) {
        this.totalForDay = totalForDay;
    }
}
