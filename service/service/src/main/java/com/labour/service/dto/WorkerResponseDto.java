package com.labour.service.dto;

import java.util.List;

public class WorkerResponseDto {

    private Long id;
    private String fullName;
    private String phoneNumber;
    private String workerType;      // e.g. "Maistry (Men)"
    private String workerTypeCode;  // e.g. "MAISTRY"
    private String labourTypeCode;
    private String labourTypeName;
    private Double perDaySalary;

    // ✅ List of all projects this worker is assigned to
    private List<WorkerProjectSummaryDto> projects;

    // Getters and setters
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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getWorkerType() {
        return workerType;
    }

    public void setWorkerType(String workerType) {
        this.workerType = workerType;
    }

    public String getWorkerTypeCode() {
        return workerTypeCode;
    }

    public void setWorkerTypeCode(String workerTypeCode) {
        this.workerTypeCode = workerTypeCode;
    }

    public String getLabourTypeCode() {
        return labourTypeCode;
    }

    public void setLabourTypeCode(String labourTypeCode) {
        this.labourTypeCode = labourTypeCode;
    }

    public String getLabourTypeName() {
        return labourTypeName;
    }

    public void setLabourTypeName(String labourTypeName) {
        this.labourTypeName = labourTypeName;
    }

    public Double getPerDaySalary() {
        return perDaySalary;
    }

    public void setPerDaySalary(Double perDaySalary) {
        this.perDaySalary = perDaySalary;
    }

    public List<WorkerProjectSummaryDto> getProjects() {
        return projects;
    }

    public void setProjects(List<WorkerProjectSummaryDto> projects) {
        this.projects = projects;
    }
}
