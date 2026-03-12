package com.labour.service.repository;

import com.labour.service.entity.Worker;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface WorkerRepository extends JpaRepository<Worker, Long> {
    
    @Query("SELECT w FROM Worker w LEFT JOIN FETCH w.projectAssignments pa LEFT JOIN FETCH pa.project WHERE w.id = :id")
    Optional<Worker> findByIdWithProjects(@Param("id") Long id);
}
