package com.labour.payroll.payroll_invoice_service.dto;


public class ProjectCostDto {

    private Long projectId;
    private String projectName;
    private Double amount;

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
}
