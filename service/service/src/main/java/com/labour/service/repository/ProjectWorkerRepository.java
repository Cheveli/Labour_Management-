package com.labour.service.repository;

import com.labour.service.entity.ProjectWorker;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProjectWorkerRepository extends JpaRepository<ProjectWorker, Long> {

    // Used in WorkerService.assignWorkerToProject
    Optional<ProjectWorker> findByWorkerIdAndProjectId(Long workerId, Long projectId);

    // Used in AttendanceService to validate assignment (if you added that)
    boolean existsByWorkerIdAndProjectId(Long workerId, Long projectId);
}
