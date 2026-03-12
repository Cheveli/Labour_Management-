package com.labour.service.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "labour_type_settings")
public class LabourTypeSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // e.g. MAISTRY, LABOUR, PARADAKU
    @Column(nullable = false, unique = true)
    private String typeCode;

    @Column(nullable = false)
    private String displayName;

    @Column(nullable = false)
    private Double defaultPerDaySalary;

    // getters and setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTypeCode() {
        return typeCode;
    }

    public void setTypeCode(String typeCode) {
        this.typeCode = typeCode;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public Double getDefaultPerDaySalary() {
        return defaultPerDaySalary;
    }

    public void setDefaultPerDaySalary(Double defaultPerDaySalary) {
        this.defaultPerDaySalary = defaultPerDaySalary;
    }
}