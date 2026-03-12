package com.labour.service.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "workers")
public class Worker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String fullName;

    @Column(nullable = false)
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WorkerType workerType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "labour_type_id", nullable = false)
    private LabourTypeSetting labourType;

    @Column(name = "per_day_salary")
    private Double perDaySalary;

    // Many assignments (worker ↔ project, via ProjectWorker)
    @OneToMany(mappedBy = "worker", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ProjectWorker> projectAssignments = new ArrayList<>();

    public Worker() {
    }

    // Getters & Setters
    public Long getId() { 
        return id; 
    }

    public void setId(Long id) { 
        this.id = id; 
    }

    public String getFullName() { 
        return fullName; 
    }

    public void setFullName(String fullName) { 
        this.fullName = fullName; 
    }

    public String getPhoneNumber() { 
        return phoneNumber; 
    }

    public void setPhoneNumber(String phoneNumber) { 
        this.phoneNumber = phoneNumber; 
    }

    public WorkerType getWorkerType() { 
        return workerType; 
    }

    public void setWorkerType(WorkerType workerType) { 
        this.workerType = workerType; 
    }

    public LabourTypeSetting getLabourType() { 
        return labourType; 
    }

    public void setLabourType(LabourTypeSetting labourType) { 
        this.labourType = labourType; 
    }

    public Double getPerDaySalary() { 
        return perDaySalary; 
    }

    public void setPerDaySalary(Double perDaySalary) { 
        this.perDaySalary = perDaySalary; 
    }

    public List<ProjectWorker> getProjectAssignments() { 
        return projectAssignments; 
    }

    public void setProjectAssignments(List<ProjectWorker> projectAssignments) { 
        this.projectAssignments = projectAssignments; 
    }
}
