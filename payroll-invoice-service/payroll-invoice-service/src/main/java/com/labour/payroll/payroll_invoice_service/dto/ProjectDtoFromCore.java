 package com.labour.payroll.payroll_invoice_service.dto;
public class ProjectDtoFromCore {
    private Long id;
    private String projectName;
    private String projectAddress;
    private String status;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public String getProjectAddress() { return projectAddress; }
    public void setProjectAddress(String projectAddress) { this.projectAddress = projectAddress; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
