package com.labour.service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.labour.service.entity.Project;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
}