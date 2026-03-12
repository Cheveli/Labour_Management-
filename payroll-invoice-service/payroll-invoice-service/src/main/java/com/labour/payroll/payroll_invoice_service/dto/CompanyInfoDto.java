package com.labour.payroll.payroll_invoice_service.dto;

public class CompanyInfoDto {

    private String companyName;
    private String ownerName;
    private String ownerPhone;
    private String address;

    public CompanyInfoDto(String companyName, String ownerName, String ownerPhone, String address) {
        this.companyName = companyName;
        this.ownerName = ownerName;
        this.ownerPhone = ownerPhone;
        this.address = address;
    }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public String getOwnerPhone() { return ownerPhone; }
    public void setOwnerPhone(String ownerPhone) { this.ownerPhone = ownerPhone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}
