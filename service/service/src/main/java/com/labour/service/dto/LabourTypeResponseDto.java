package com.labour.service.dto;


import lombok.Data;

@Data
public class LabourTypeResponseDto {

    public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getTypeCode() {
		return typeCode;
	}
	public void setTypeCode(String typeCode) {
		this.typeCode = typeCode;
	}
	public String getDisplayName() {
		return displayName;
	}
	public void setDisplayName(String displayName) {
		this.displayName = displayName;
	}
	public Double getDefaultPerDaySalary() {
		return defaultPerDaySalary;
	}
	public void setDefaultPerDaySalary(Double defaultPerDaySalary) {
		this.defaultPerDaySalary = defaultPerDaySalary;
	}
	private Long id;
    private String typeCode;
    private String displayName;
    private Double defaultPerDaySalary;
}