package com.portfolio.portfolio.repository;

import com.portfolio.portfolio.entity.Project;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, UUID> {
    List<Project> findAllByOrderByStartDesc();
}
