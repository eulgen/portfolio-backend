package com.portfolio.portfolio.service;

import com.portfolio.portfolio.dto.*;
import com.portfolio.portfolio.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PortfolioService {

    private final ProfileRepository profiles;
    private final SkillCategoryRepository categories;
    private final ExperienceRepository experiences;
    private final ProjectRepository projects;

    @Transactional(readOnly = true)
    public PortfolioDto get() {
        return new PortfolioDto(
                profiles.findAll().stream().findFirst().map(ProfileDto::from).orElseGet(ProfileDto::empty),
                categories.findAllByOrderByDisplayOrderAsc().stream().map(SkillCategoryDto::from).toList(),
                experiences.findAllByOrderByStartDesc().stream().map(ExperienceDto::from).toList(),
                projects.findAllByOrderByStartDesc().stream().map(ProjectDto::from).toList());
    }
}
