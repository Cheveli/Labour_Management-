package com.labour.service.dto;




public class WorkerAssignResponseDto {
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
	public Double getPerDaySalary() {
		return perDaySalary;
	}
	public void setPerDaySalary(Double perDaySalary) {
		this.perDaySalary = perDaySalary;
	}
	public String getAssignedProjectName() {
		return assignedProjectName;
	}
	public void setAssignedProjectName(String assignedProjectName) {
		this.assignedProjectName = assignedProjectName;
	}
	public String getProjectStatus() {
		return projectStatus;
	}
	public void setProjectStatus(String projectStatus) {
		this.projectStatus = projectStatus;
	}
	private Long id;
    private String fullName;
    private String phoneNumber;
    private String workerType;
    private String workerTypeCode;
    private Double perDaySalary;
    private String assignedProjectName;  // ✅ NEW: Project info
    private String projectStatus;
}
