package com.labour.payroll.payroll_invoice_service.dto;

import jakarta.validation.constraints.NotBlank;

public class UpdatePaymentStatusRequestDto {

    @NotBlank(message = "Mode is required")
    private String mode;    // CASH or ONLINE

    private String remarks; // optional

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
