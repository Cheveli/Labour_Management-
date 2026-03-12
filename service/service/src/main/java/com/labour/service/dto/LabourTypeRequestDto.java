package com.labour.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;


public class LabourTypeRequestDto {

    

	@NotBlank
	 @Pattern(regexp = "^(MAISTRY|LABOUR|PARADAKU)$", 
     message = "Type code must be exactly: MAISTRY, LABOUR, or PARADAKU")
    private String typeCode; // MAISTRY, LABOUR, PARADAKU

    @NotBlank
    private String displayName;

    @NotNull
    private Double defaultPerDaySalary;
    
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
}