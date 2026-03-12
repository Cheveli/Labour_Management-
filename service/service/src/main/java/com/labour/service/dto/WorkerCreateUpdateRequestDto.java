package com.labour.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class WorkerCreateUpdateRequestDto {
    
    @NotBlank(message = "Full name is required")
    private String fullName;
    
    @NotBlank(message = "Phone number is required")
    private String phoneNumber;
    
    @NotBlank(message = "Worker type is required")
    @Pattern(regexp = "^(MAISTRY|LABOUR|PARADAKU)$", 
    message = "Worker type must be exactly: MAISTRY, LABOUR, or PARADAKU")
    private String workerType; // MAISTRY, LABOUR, PARADAKU
    
    @NotBlank(message = "Labour type code is required")
    private String labourTypeCode;
    
    private Double customPerDaySalary;

    // Getters & Setters
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getWorkerType() { return workerType; }
    public void setWorkerType(String workerType) { this.workerType = workerType; }
    public String getLabourTypeCode() { return labourTypeCode; }
    public void setLabourTypeCode(String labourTypeCode) { this.labourTypeCode = labourTypeCode; }
    public Double getCustomPerDaySalary() { return customPerDaySalary; }
    public void setCustomPerDaySalary(Double customPerDaySalary) { this.customPerDaySalary = customPerDaySalary; }
}
