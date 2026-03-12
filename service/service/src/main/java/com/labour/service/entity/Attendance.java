package com.labour.service.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "attendance",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"worker_id", "project_id", "attendance_date"})
       })
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Which worker
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "worker_id", nullable = false)
    private Worker worker;

    // Which project
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(name = "attendance_date", nullable = false)
    private LocalDate attendanceDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AttendanceStatus status; // FULL_DAY, HALF_DAY, ABSENT

    // Optional overtime in hours
    @Column(name = "overtime_hours")
    private Double overtimeHours;

    // Optional extra fixed amount
    @Column(name = "overtime_amount")
    private Double overtimeAmount;

    public Attendance() {}

    // Getters & Setters
    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public Worker getWorker() { return worker; }

    public void setWorker(Worker worker) { this.worker = worker; }

    public Project getProject() { return project; }

    public void setProject(Project project) { this.project = project; }

    public LocalDate getAttendanceDate() { return attendanceDate; }

    public void setAttendanceDate(LocalDate attendanceDate) { this.attendanceDate = attendanceDate; }

    public AttendanceStatus getStatus() { return status; }

    public void setStatus(AttendanceStatus status) { this.status = status; }

    public Double getOvertimeHours() { return overtimeHours; }

    public void setOvertimeHours(Double overtimeHours) { this.overtimeHours = overtimeHours; }

    public Double getOvertimeAmount() { return overtimeAmount; }

    public void setOvertimeAmount(Double overtimeAmount) { this.overtimeAmount = overtimeAmount; }
}
