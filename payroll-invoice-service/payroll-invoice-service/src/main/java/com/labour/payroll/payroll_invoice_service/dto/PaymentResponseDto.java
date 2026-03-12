package com.labour.payroll.payroll_invoice_service.dto;

import java.util.List;

public class PaymentResponseDto {

    // New: ID of saved payment
    private Long paymentId;

    private Long workerId;
    private String workerName;
    private String startDate;
    private String endDate;
    private Double perDaySalary;
    private Double totalDays;
    private Double totalOvertimeAmount;
    private Double totalPayable;

    private List<DailyPaymentDetailDto> dailyDetails;

    public Long getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Long paymentId) {
        this.paymentId = paymentId;
    }

    public Long getWorkerId() {
        return workerId;
    }

    public void setWorkerId(Long workerId) {
        this.workerId = workerId;
    }

    public String getWorkerName() {
        return workerName;
    }

    public void setWorkerName(String workerName) {
        this.workerName = workerName;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public Double getPerDaySalary() {
        return perDaySalary;
    }

    public void setPerDaySalary(Double perDaySalary) {
        this.perDaySalary = perDaySalary;
    }

    public Double getTotalDays() {
        return totalDays;
    }

    public void setTotalDays(Double totalDays) {
        this.totalDays = totalDays;
    }

    public Double getTotalOvertimeAmount() {
        return totalOvertimeAmount;
    }

    public void setTotalOvertimeAmount(Double totalOvertimeAmount) {
        this.totalOvertimeAmount = totalOvertimeAmount;
    }

    public Double getTotalPayable() {
        return totalPayable;
    }

    public void setTotalPayable(Double totalPayable) {
        this.totalPayable = totalPayable;
    }

    public List<DailyPaymentDetailDto> getDailyDetails() {
        return dailyDetails;
    }

    public void setDailyDetails(List<DailyPaymentDetailDto> dailyDetails) {
        this.dailyDetails = dailyDetails;
    }
}
