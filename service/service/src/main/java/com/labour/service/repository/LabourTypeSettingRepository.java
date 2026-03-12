package com.labour.service.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.labour.service.entity.LabourTypeSetting;

import java.util.Optional;

@Repository
public interface LabourTypeSettingRepository extends JpaRepository<LabourTypeSetting, Long> {
    Optional<LabourTypeSetting> findByTypeCode(String typeCode);
}