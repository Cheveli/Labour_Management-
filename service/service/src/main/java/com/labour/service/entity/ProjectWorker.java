package com.labour.service.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "project_workers", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"worker_id", "project_id"})
})
public class ProjectWorker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "worker_id", nullable = false)
    private Worker worker;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(nullable = false)
    private LocalDateTime assignedDate;

    public ProjectWorker() {}

    public Long getId() { 
        return id; 
    }

    public void setId(Long id) { 
        this.id = id; 
    }

    public Worker getWorker() { 
        return worker; 
    }

    public void setWorker(Worker worker) { 
        this.worker = worker; 
    }

    public Project getProject() { 
        return project; 
    }

    public void setProject(Project project) { 
        this.project = project; 
    }

    public LocalDateTime getAssignedDate() { 
        return assignedDate; 
    }

    public void setAssignedDate(LocalDateTime assignedDate) { 
        this.assignedDate = assignedDate; 
    }
}
