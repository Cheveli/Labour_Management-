package com.labour.service.controller;

import com.labour.service.dto.AttendanceRequestDto;
import com.labour.service.dto.AttendanceResponseDto;
import com.labour.service.service.AttendanceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    // Mark attendance for a day (worker + project)
    @PostMapping
    public ResponseEntity<AttendanceResponseDto> mark(@Valid @RequestBody AttendanceRequestDto dto) {
        AttendanceResponseDto saved = attendanceService.markAttendance(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // Get weekly attendance for a worker (across all projects)
    @GetMapping("/worker/{workerId}")
    public ResponseEntity<List<AttendanceResponseDto>> getWorkerAttendance(
            @PathVariable Long workerId,
            @RequestParam String startDate,
            @RequestParam String endDate) {

        List<AttendanceResponseDto> list = attendanceService.getWorkerAttendanceInRange(workerId, startDate, endDate);
        return ResponseEntity.ok(list);
    }
    
    
 // ADD THIS NEW METHOD to your existing AttendanceController
    @GetMapping("/range")
    public ResponseEntity<List<AttendanceResponseDto>> getAttendanceForDateRange(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);
        
        List<AttendanceResponseDto> attendance = attendanceService.getAttendanceBetween(start, end);
        return ResponseEntity.ok(attendance);
    }

    
    
}
