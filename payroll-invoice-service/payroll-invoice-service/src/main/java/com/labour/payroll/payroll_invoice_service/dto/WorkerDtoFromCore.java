package com.labour.payroll.payroll_invoice_service.dto;

public class WorkerDtoFromCore {

    private Long id;
    private String fullName;
    private Double perDaySalary;
    private String phoneNumber;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Double getPerDaySalary() {
        return perDaySalary;
    }

    public void setPerDaySalary(Double perDaySalary) {
        this.perDaySalary = perDaySalary;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}
