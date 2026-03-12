package com.labour.service.service;

import com.labour.service.dto.ProjectRequestDto;
import com.labour.service.dto.ProjectResponseDto;
import com.labour.service.entity.Project;
import com.labour.service.exception.ResourceNotFoundException;
import com.labour.service.mapper.ProjectMapper;
import com.labour.service.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    public ProjectResponseDto createProject(ProjectRequestDto dto) {
        Project project = ProjectMapper.toEntity(dto);
        Project saved = projectRepository.save(project);
        return ProjectMapper.toDto(saved);
    }

    public ProjectResponseDto getProject(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + id));
        return ProjectMapper.toDto(project);
    }

    public List<ProjectResponseDto> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(ProjectMapper::toDto)
                .collect(Collectors.toList());
    }

    public ProjectResponseDto updateProject(Long id, ProjectRequestDto dto) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + id));

        project.setProjectName(dto.getProjectName());
        project.setProjectAddress(dto.getProjectAddress());
        project.setStatus(dto.getStatus());

        Project saved = projectRepository.save(project);
        return ProjectMapper.toDto(saved);
    }

    public void deleteProject(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + id));
        projectRepository.delete(project);
    }
}
