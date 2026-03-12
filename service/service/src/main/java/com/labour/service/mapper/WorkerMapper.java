package com.labour.service.mapper;

import com.labour.service.dto.WorkerProjectSummaryDto;
import com.labour.service.dto.WorkerResponseDto;
import com.labour.service.entity.ProjectWorker;
import com.labour.service.entity.Worker;

import java.util.ArrayList;
import java.util.List;

public class WorkerMapper {

    public static WorkerResponseDto toDto(Worker worker) {
        WorkerResponseDto dto = new WorkerResponseDto();
        dto.setId(worker.getId());
        dto.setFullName(worker.getFullName());
        dto.setPhoneNumber(worker.getPhoneNumber());
        dto.setWorkerType(worker.getWorkerType().getDisplayName());
        dto.setWorkerTypeCode(worker.getWorkerType().getCode());
        dto.setLabourTypeCode(worker.getLabourType().getTypeCode());
        dto.setLabourTypeName(worker.getLabourType().getDisplayName());
        dto.setPerDaySalary(worker.getPerDaySalary());

        // Map all assigned projects
        List<WorkerProjectSummaryDto> projects = new ArrayList<>();
        if (worker.getProjectAssignments() != null && !worker.getProjectAssignments().isEmpty()) {
            for (ProjectWorker assignment : worker.getProjectAssignments()) {
                WorkerProjectSummaryDto p = new WorkerProjectSummaryDto();
                p.setProjectId(assignment.getProject().getId());
                p.setProjectName(assignment.getProject().getProjectName());
                p.setProjectStatus(assignment.getProject().getStatus());
                projects.add(p);
            }
        }
        dto.setProjects(projects);

        return dto;
    }
}
