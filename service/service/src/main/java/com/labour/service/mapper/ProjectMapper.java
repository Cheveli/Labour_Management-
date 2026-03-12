package com.labour.service.mapper;

import com.labour.service.dto.ProjectRequestDto;
import com.labour.service.dto.ProjectResponseDto;
import com.labour.service.entity.Project;

public class ProjectMapper {

	public static Project toEntity(ProjectRequestDto dto) {
        Project project = new Project();
        project.setProjectName(dto.getProjectName());
        project.setProjectAddress(dto.getProjectAddress());
        project.setStatus(dto.getStatus());
        return project;
    }

    public static ProjectResponseDto toDto(Project project) {
        ProjectResponseDto dto = new ProjectResponseDto();
        dto.setId(project.getId());
        dto.setProjectName(project.getProjectName());
        dto.setProjectAddress(project.getProjectAddress());
        dto.setStatus(project.getStatus());
        return dto;
    }
}