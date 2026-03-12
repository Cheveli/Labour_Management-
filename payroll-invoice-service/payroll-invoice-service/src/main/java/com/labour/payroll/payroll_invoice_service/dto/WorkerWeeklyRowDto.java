package com.labour.payroll.payroll_invoice_service.dto;

public class WorkerWeeklyRowDto {

    private Long workerId;
    private String workerName;
    private String phoneNumber;
    private Double sunday;     // Amount for Sun
    private Double monday;     // Amount for Mon
    private Double tuesday;    // Amount for Tue
    private Double wednesday;  // Amount for Wed
    private Double thursday;   // Amount for Thu
    private Double friday;     // Amount for Fri
    private Double saturday;   // Amount for Sat
    private Double weeklyTotal;

    // Getters & Setters
    public Long getWorkerId() { return workerId; }
    public void setWorkerId(Long workerId) { this.workerId = workerId; }

    public String getWorkerName() { return workerName; }
    public void setWorkerName(String workerName) { this.workerName = workerName; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public Double getSunday() { return sunday; }
    public void setSunday(Double sunday) { this.sunday = sunday; }

    public Double getMonday() { return monday; }
    public void setMonday(Double monday) { this.monday = monday; }

    public Double getTuesday() { return tuesday; }
    public void setTuesday(Double tuesday) { this.tuesday = tuesday; }

    public Double getWednesday() { return wednesday; }
    public void setWednesday(Double wednesday) { this.wednesday = wednesday; }

    public Double getThursday() { return thursday; }
    public void setThursday(Double thursday) { this.thursday = thursday; }

    public Double getFriday() { return friday; }
    public void setFriday(Double friday) { this.friday = friday; }

    public Double getSaturday() { return saturday; }
    public void setSaturday(Double saturday) { this.saturday = saturday; }

    public Double getWeeklyTotal() { return weeklyTotal; }
    public void setWeeklyTotal(Double weeklyTotal) { this.weeklyTotal = weeklyTotal; }
}
