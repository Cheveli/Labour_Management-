package com.labour.service.service;

import com.labour.service.dto.WorkerAssignRequestDto;
import com.labour.service.dto.WorkerCreateUpdateRequestDto;
import com.labour.service.dto.WorkerResponseDto;
import com.labour.service.entity.LabourTypeSetting;
import com.labour.service.entity.Project;
import com.labour.service.entity.ProjectWorker;
import com.labour.service.entity.Worker;
import com.labour.service.entity.WorkerType;
import com.labour.service.exception.ResourceNotFoundException;
import com.labour.service.mapper.WorkerMapper;
import com.labour.service.repository.LabourTypeSettingRepository;
import com.labour.service.repository.ProjectRepository;
import com.labour.service.repository.ProjectWorkerRepository;
import com.labour.service.repository.WorkerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class WorkerService {

    private final WorkerRepository workerRepository;
    private final LabourTypeSettingRepository labourTypeSettingRepository;
    private final ProjectRepository projectRepository;
    private final ProjectWorkerRepository projectWorkerRepository;

    public WorkerService(WorkerRepository workerRepository, 
                        LabourTypeSettingRepository labourTypeSettingRepository,
                        ProjectRepository projectRepository,
                        ProjectWorkerRepository projectWorkerRepository) {
        this.workerRepository = workerRepository;
        this.labourTypeSettingRepository = labourTypeSettingRepository;
        this.projectRepository = projectRepository;
        this.projectWorkerRepository = projectWorkerRepository;
    }

    public WorkerResponseDto createWorker(WorkerCreateUpdateRequestDto dto) {
        // STRICT VALIDATION - only exact 3 spellings allowed
        String workerTypeStr = dto.getWorkerType();
        if (!"MAISTRY".equalsIgnoreCase(workerTypeStr) && 
            !"LABOUR".equalsIgnoreCase(workerTypeStr) && 
            !"PARADAKU".equalsIgnoreCase(workerTypeStr)) {
            throw new ResourceNotFoundException("Invalid worker type: " + workerTypeStr + 
                ". Allowed only: MAISTRY, LABOUR, PARADAKU (exact spelling required)");
        }

        LabourTypeSetting type = labourTypeSettingRepository.findByTypeCode(dto.getLabourTypeCode())
                .orElseThrow(() -> new ResourceNotFoundException("Labour type not found: " + dto.getLabourTypeCode()));

        Worker worker = new Worker();
        worker.setFullName(dto.getFullName());
        worker.setPhoneNumber(dto.getPhoneNumber());
        worker.setWorkerType(WorkerType.valueOf(workerTypeStr.toUpperCase()));
        worker.setLabourType(type);
        
        // Store FINAL salary in perDaySalary column
        Double finalSalary = dto.getCustomPerDaySalary() != null 
            ? dto.getCustomPerDaySalary() 
            : type.getDefaultPerDaySalary();
        worker.setPerDaySalary(finalSalary);

        Worker saved = workerRepository.save(worker);
        return WorkerMapper.toDto(saved);
    }

    public WorkerResponseDto getWorker(Long id) {
        Worker worker = workerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Worker not found: " + id));
        
        // ✅ FIX: Force load project assignments
        if (worker.getProjectAssignments() != null) {
            worker.getProjectAssignments().size(); // Triggers lazy loading
        }
        
        return WorkerMapper.toDto(worker);
    }

    public List<WorkerResponseDto> getAllWorkers() {
        List<Worker> workers = workerRepository.findAll();
        return workers.stream()
                .map(worker -> {
                    // ✅ FIX: Force load for each worker
                    if (worker.getProjectAssignments() != null) {
                        worker.getProjectAssignments().size();
                    }
                    return WorkerMapper.toDto(worker);
                })
                .collect(Collectors.toList());
    }

    public WorkerResponseDto updateWorker(Long id, WorkerCreateUpdateRequestDto dto) {
        Worker worker = workerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Worker not found: " + id));

        // STRICT VALIDATION - same check
        String workerTypeStr = dto.getWorkerType();
        if (!"MAISTRY".equalsIgnoreCase(workerTypeStr) && 
            !"LABOUR".equalsIgnoreCase(workerTypeStr) && 
            !"PARADAKU".equalsIgnoreCase(workerTypeStr)) {
            throw new ResourceNotFoundException("Invalid worker type: " + workerTypeStr + 
                ". Allowed only: MAISTRY, LABOUR, PARADAKU (exact spelling required)");
        }

        LabourTypeSetting type = labourTypeSettingRepository.findByTypeCode(dto.getLabourTypeCode())
                .orElseThrow(() -> new ResourceNotFoundException("Labour type not found: " + dto.getLabourTypeCode()));

        worker.setFullName(dto.getFullName());
        worker.setPhoneNumber(dto.getPhoneNumber());
        worker.setWorkerType(WorkerType.valueOf(workerTypeStr.toUpperCase()));
        worker.setLabourType(type);
        
        // Update FINAL salary in perDaySalary column
        Double finalSalary = dto.getCustomPerDaySalary() != null 
            ? dto.getCustomPerDaySalary() 
            : type.getDefaultPerDaySalary();
        worker.setPerDaySalary(finalSalary);

        Worker saved = workerRepository.save(worker);
        return WorkerMapper.toDto(saved);
    }

    public void deleteWorker(Long id) {
        if (!workerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Worker not found: " + id);
        }
        workerRepository.deleteById(id);
    }



    /**
     * ✅ FULLY IMPLEMENTED: Real project assignment with lazy loading fix
     */
    public WorkerResponseDto assignWorkerToProject(WorkerAssignRequestDto dto) {
        Worker worker = workerRepository.findById(dto.getWorkerId())
                .orElseThrow(() -> new ResourceNotFoundException("Worker not found: " + dto.getWorkerId()));
        
        Project project = projectRepository.findById(dto.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + dto.getProjectId()));

        // Check if already assigned to this project
        Optional<ProjectWorker> existingAssignment = projectWorkerRepository.findByWorkerIdAndProjectId(
            dto.getWorkerId(), dto.getProjectId());
        if (existingAssignment.isPresent()) {
            throw new ResourceNotFoundException("Worker is already assigned to this project");
        }

        // Create new assignment record
        ProjectWorker assignment = new ProjectWorker();
        assignment.setWorker(worker);
        assignment.setProject(project);
        assignment.setAssignedDate(LocalDateTime.now());
        
        projectWorkerRepository.save(assignment);

        // ✅ FIX: Reload worker WITH project assignments loaded
        Worker workerWithProjects = workerRepository.findById(dto.getWorkerId())
                .orElseThrow(() -> new ResourceNotFoundException("Worker not found"));
        
        // Force load project assignments (Hibernate trick)
        if (workerWithProjects.getProjectAssignments() != null) {
            workerWithProjects.getProjectAssignments().size(); // Triggers lazy loading
        }
        
        return WorkerMapper.toDto(workerWithProjects);
    }
}
