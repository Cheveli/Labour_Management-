package com.labour.payroll.payroll_invoice_service.service;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.labour.payroll.payroll_invoice_service.dto.AttendanceDtoFromCore;
import com.labour.payroll.payroll_invoice_service.dto.ProjectDtoFromCore;
import com.labour.payroll.payroll_invoice_service.dto.WorkerDtoFromCore;

import java.util.List;

@FeignClient(
        name = "CORE-LABOUR-SERVICE"   // ✅ use Eureka service-id, remove url
)
public interface CoreLabourClient {

    @GetMapping("/api/workers/{id}")
    WorkerDtoFromCore getWorkerById(@PathVariable("id") Long id);

    @GetMapping("/api/attendance/worker/{workerId}")
    List<AttendanceDtoFromCore> getAttendanceForWorker(
            @PathVariable("workerId") Long workerId,
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate);

    @GetMapping("/api/workers")
    List<WorkerDtoFromCore> getAllWorkers();

    @GetMapping("/api/attendance/range")
    List<AttendanceDtoFromCore> getAttendanceForDateRange(
            @RequestParam String startDate,
            @RequestParam String endDate
    );

    @GetMapping("/api/projects/{id}")
    ProjectDtoFromCore getProjectById(@PathVariable("id") Long id);
}
