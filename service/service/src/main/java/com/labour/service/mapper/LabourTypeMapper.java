package com.labour.service.mapper;

import com.labour.service.dto.LabourTypeRequestDto;
import com.labour.service.dto.LabourTypeResponseDto;
import com.labour.service.entity.LabourTypeSetting;

public class LabourTypeMapper {


    public static LabourTypeSetting toEntity(LabourTypeRequestDto dto) {
        LabourTypeSetting entity = new LabourTypeSetting();
        entity.setTypeCode(dto.getTypeCode());
        entity.setDisplayName(dto.getDisplayName());
        entity.setDefaultPerDaySalary(dto.getDefaultPerDaySalary());
        return entity;
    }
    public static LabourTypeResponseDto toDto(LabourTypeSetting entity) {
        LabourTypeResponseDto dto = new LabourTypeResponseDto();
        dto.setId(entity.getId());
        dto.setTypeCode(entity.getTypeCode());
        dto.setDisplayName(entity.getDisplayName());
        dto.setDefaultPerDaySalary(entity.getDefaultPerDaySalary());
        return dto;
    }
}