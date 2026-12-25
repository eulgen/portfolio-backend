package com.portfolio.portfolio.repository;

import com.portfolio.portfolio.entity.Skill;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SkillRepository extends JpaRepository<Skill, UUID> {}
