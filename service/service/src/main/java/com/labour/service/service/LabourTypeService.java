package com.labour.service.service;

import com.labour.service.dto.LabourTypeRequestDto;
import com.labour.service.dto.LabourTypeResponseDto;
import com.labour.service.entity.LabourTypeSetting;
import com.labour.service.exception.ResourceNotFoundException;
import com.labour.service.mapper.LabourTypeMapper;
import com.labour.service.repository.LabourTypeSettingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class LabourTypeService {

    private final LabourTypeSettingRepository repository;

    public LabourTypeService(LabourTypeSettingRepository repository) {
        this.repository = repository;
    }

    public LabourTypeResponseDto create(LabourTypeRequestDto dto) {
        LabourTypeSetting entity = LabourTypeMapper.toEntity(dto);
        LabourTypeSetting saved = repository.save(entity);
        return LabourTypeMapper.toDto(saved);
    }

    public List<LabourTypeResponseDto> getAll() {
        return repository.findAll()
                .stream()
                .map(LabourTypeMapper::toDto)
                .collect(Collectors.toList());
    }

    public LabourTypeResponseDto getById(Long id) {
        LabourTypeSetting entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Labour type not found: " + id));
        return LabourTypeMapper.toDto(entity);
    }
    public LabourTypeResponseDto update(Long id, LabourTypeRequestDto dto) {
        LabourTypeSetting entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Labour type not found: " + id));
        
        entity.setTypeCode(dto.getTypeCode());
        entity.setDisplayName(dto.getDisplayName());
        entity.setDefaultPerDaySalary(dto.getDefaultPerDaySalary());
        
        LabourTypeSetting saved = repository.save(entity);
        return LabourTypeMapper.toDto(saved);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Labour type not found: " + id);
        }
        repository.deleteById(id);
    }

}
