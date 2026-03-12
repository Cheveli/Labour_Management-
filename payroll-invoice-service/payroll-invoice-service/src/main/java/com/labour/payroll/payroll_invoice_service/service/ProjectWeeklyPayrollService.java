package com.labour.payroll.payroll_invoice_service.service;

import com.labour.payroll.payroll_invoice_service.dto.AttendanceDtoFromCore;
import com.labour.payroll.payroll_invoice_service.dto.ProjectDtoFromCore;
import com.labour.payroll.payroll_invoice_service.dto.ProjectWeeklyPayrollReportDto;
import com.labour.payroll.payroll_invoice_service.dto.WorkerDtoFromCore;
import com.labour.payroll.payroll_invoice_service.dto.WorkerWeeklyRowDto;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProjectWeeklyPayrollService {

    private final CoreLabourClient coreLabourClient;

    public ProjectWeeklyPayrollService(CoreLabourClient coreLabourClient) {
        this.coreLabourClient = coreLabourClient;
    }

    public ProjectWeeklyPayrollReportDto getProjectWeeklyPayroll(Long projectId, String weekStartDate) {
        LocalDate startDate = LocalDate.parse(weekStartDate);

        if (startDate.getDayOfWeek() != DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException("Week must start on Sunday");
        }

        LocalDate endDate = startDate.plusDays(6);

        // ✅ DYNAMIC PROJECT NAME FROM LABOUR SERVICE
        String projectName = resolveProjectName(projectId);

        List<WorkerDtoFromCore> allWorkers = coreLabourClient.getAllWorkers();
        if (allWorkers == null) {
            allWorkers = new ArrayList<>();
        }

        List<AttendanceDtoFromCore> allAttendance = coreLabourClient.getAttendanceForDateRange(
                startDate.toString(), endDate.toString()
        );

        // only this project's attendance
        List<AttendanceDtoFromCore> projectAttendance = allAttendance.stream()
                .filter(a -> a.getProjectId().equals(projectId))
                .collect(Collectors.toList());

        Set<Long> workerIdsInProject = projectAttendance.stream()
                .map(AttendanceDtoFromCore::getWorkerId)
                .collect(Collectors.toSet());

        List<WorkerDtoFromCore> projectWorkers = allWorkers.stream()
                .filter(w -> workerIdsInProject.contains(w.getId()))
                .collect(Collectors.toList());

        Map<Long, List<AttendanceDtoFromCore>> attendanceByWorker = projectAttendance.stream()
                .collect(Collectors.groupingBy(AttendanceDtoFromCore::getWorkerId));

        List<WorkerWeeklyRowDto> workerRows = new ArrayList<>();
        double projectTotal = 0.0;

        for (WorkerDtoFromCore worker : projectWorkers) {
            WorkerWeeklyRowDto row = new WorkerWeeklyRowDto();
            row.setWorkerId(worker.getId());
            row.setWorkerName(worker.getFullName());
            row.setPhoneNumber(worker.getPhoneNumber());

            List<AttendanceDtoFromCore> workerAttendance =
                    attendanceByWorker.getOrDefault(worker.getId(), new ArrayList<>());

            Map<LocalDate, AttendanceDtoFromCore> attendanceMap = workerAttendance.stream()
                    .collect(Collectors.toMap(
                            att -> LocalDate.parse(att.getAttendanceDate()),
                            att -> att
                    ));

            double dailyRate = worker.getPerDaySalary() != null ? worker.getPerDaySalary() : 0.0;
            double weeklyTotal = 0.0;

            LocalDate current = startDate;
            while (!current.isAfter(endDate)) {
                double amount = 0.0;
                AttendanceDtoFromCore att = attendanceMap.get(current);
                if (att != null) {
                    if ("FULL_DAY".equalsIgnoreCase(att.getStatus())) {
                        double overtime = att.getOvertimeAmount() != null ? att.getOvertimeAmount() : 0.0;
                        amount = dailyRate + overtime;
                    } else if ("HALF_DAY".equalsIgnoreCase(att.getStatus())) {
                        amount = dailyRate / 2;
                    }
                }

                DayOfWeek dow = current.getDayOfWeek();
                switch (dow) {
                    case SUNDAY:    row.setSunday(amount);    break;
                    case MONDAY:    row.setMonday(amount);    break;
                    case TUESDAY:   row.setTuesday(amount);   break;
                    case WEDNESDAY: row.setWednesday(amount); break;
                    case THURSDAY:  row.setThursday(amount);  break;
                    case FRIDAY:    row.setFriday(amount);    break;
                    case SATURDAY:  row.setSaturday(amount);  break;
                }

                weeklyTotal += amount;
                current = current.plusDays(1);
            }

            row.setWeeklyTotal(weeklyTotal);
            workerRows.add(row);
            projectTotal += weeklyTotal;
        }

        ProjectWeeklyPayrollReportDto report = new ProjectWeeklyPayrollReportDto();
        report.setProjectId(projectId);
        report.setProjectName(projectName);  // ✅ REAL NAME
        report.setWeekStartDate(startDate.toString());
        report.setWeekEndDate(endDate.toString());
        report.setWeekDuration(formatDateRange(startDate, endDate));
        report.setWorkerRows(workerRows);
        report.setProjectWeeklyTotal(projectTotal);

        return report;
    }

    // ✅ Call labour-service /api/projects/{id}
    private String resolveProjectName(Long projectId) {
        try {
            ProjectDtoFromCore project = coreLabourClient.getProjectById(projectId);
            if (project != null && project.getProjectName() != null && !project.getProjectName().isBlank()) {
                return project.getProjectName();
            }
        } catch (Exception e) {
            // log if you have logger, but do not break PDF
        }
        return "Project #" + projectId;
    }

    private String formatDateRange(LocalDate start, LocalDate end) {
        DateTimeFormatter f1 = DateTimeFormatter.ofPattern("MMM d");
        DateTimeFormatter f2 = DateTimeFormatter.ofPattern("MMM d, yyyy");
        return start.format(f1) + " - " + end.format(f2);
    }
}
