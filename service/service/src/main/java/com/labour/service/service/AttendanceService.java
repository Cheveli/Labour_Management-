package com.labour.service.service;

import com.labour.service.dto.AttendanceRequestDto;
import com.labour.service.dto.AttendanceResponseDto;
import com.labour.service.entity.Attendance;
import com.labour.service.entity.AttendanceStatus;
import com.labour.service.entity.Project;
import com.labour.service.entity.Worker;
import com.labour.service.exception.ResourceNotFoundException;
import com.labour.service.repository.AttendanceRepository;
import com.labour.service.repository.ProjectRepository;
import com.labour.service.repository.ProjectWorkerRepository;
import com.labour.service.repository.WorkerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final WorkerRepository workerRepository;
    private final ProjectRepository projectRepository;
    private final ProjectWorkerRepository projectWorkerRepository;

    public AttendanceService(AttendanceRepository attendanceRepository,
                             WorkerRepository workerRepository,
                             ProjectRepository projectRepository,
                             ProjectWorkerRepository projectWorkerRepository) {
        this.attendanceRepository = attendanceRepository;
        this.workerRepository = workerRepository;
        this.projectRepository = projectRepository;
        this.projectWorkerRepository = projectWorkerRepository;
    }

    public AttendanceResponseDto markAttendance(AttendanceRequestDto dto) {
        Worker worker = workerRepository.findById(dto.getWorkerId())
                .orElseThrow(() -> new ResourceNotFoundException("Worker not found: " + dto.getWorkerId()));

        Project project = projectRepository.findById(dto.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + dto.getProjectId()));

        // ✅ NEW: Check worker is assigned to this project
        boolean assigned = projectWorkerRepository.existsByWorkerIdAndProjectId(
                dto.getWorkerId(), dto.getProjectId());
        if (!assigned) {
            throw new ResourceNotFoundException(
                    "Worker " + worker.getFullName() + " is not assigned to project " + project.getProjectName());
        }

        AttendanceStatus status;
        try {
            status = AttendanceStatus.valueOf(dto.getStatus());
        } catch (IllegalArgumentException e) {
            throw new ResourceNotFoundException("Invalid attendance status: " + dto.getStatus() +
                    ". Allowed: FULL_DAY, HALF_DAY, ABSENT");
        }

        LocalDate date = LocalDate.parse(dto.getAttendanceDate());

        Attendance attendance = new Attendance();
        attendance.setWorker(worker);
        attendance.setProject(project);
        attendance.setAttendanceDate(date);
        attendance.setStatus(status);
        attendance.setOvertimeHours(dto.getOvertimeHours());
        attendance.setOvertimeAmount(dto.getOvertimeAmount());

        Attendance saved = attendanceRepository.save(attendance);
        return toDto(saved);
    }
    



    public List<AttendanceResponseDto> getWorkerAttendanceInRange(Long workerId, String startDate, String endDate) {
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);

        List<Attendance> list = attendanceRepository
                .findByWorkerIdAndAttendanceDateBetween(workerId, start, end);

        return list.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private AttendanceResponseDto toDto(Attendance attendance) {
        AttendanceResponseDto dto = new AttendanceResponseDto();
        dto.setId(attendance.getId());
        dto.setWorkerId(attendance.getWorker().getId());
        dto.setWorkerName(attendance.getWorker().getFullName());
        dto.setProjectId(attendance.getProject().getId());
        dto.setProjectName(attendance.getProject().getProjectName());
        dto.setAttendanceDate(attendance.getAttendanceDate().toString());
        dto.setStatus(attendance.getStatus().name());
        dto.setOvertimeHours(attendance.getOvertimeHours());
        dto.setOvertimeAmount(attendance.getOvertimeAmount());
        return dto;
    }
    
    
    
 // NEW: convert entity -> DTO
    private AttendanceResponseDto convertToDto(Attendance attendance) {
        AttendanceResponseDto dto = new AttendanceResponseDto();
        dto.setId(attendance.getId());
        dto.setWorkerId(attendance.getWorker().getId());
        dto.setWorkerName(attendance.getWorker().getFullName());
        dto.setProjectId(attendance.getProject().getId());
        dto.setProjectName(attendance.getProject().getProjectName());
        dto.setAttendanceDate(attendance.getAttendanceDate().toString());
        dto.setStatus(attendance.getStatus().name()); // or attendance.getStatus().toString()
        dto.setOvertimeHours(attendance.getOvertimeHours());
        dto.setOvertimeAmount(attendance.getOvertimeAmount());
        return dto;
    }

    // NEW: used by /api/attendance/range
    public List<AttendanceResponseDto> getAttendanceBetween(LocalDate start, LocalDate end) {
        List<Attendance> attendances = attendanceRepository.findByAttendanceDateBetween(start, end);
        return attendances.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

}
