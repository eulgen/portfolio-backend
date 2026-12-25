package com.portfolio.portfolio.repository;

import com.portfolio.portfolio.entity.SkillCategory;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SkillCategoryRepository extends JpaRepository<SkillCategory, UUID> {
    List<SkillCategory> findAllByOrderByDisplayOrderAsc();
}
