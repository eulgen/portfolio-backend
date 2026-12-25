package com.portfolio.portfolio.dto;

import java.util.List;

public record PortfolioDto(
        ProfileDto profile,
        List<SkillCategoryDto> skillCategories,
        List<ExperienceDto> experiences,
        List<ProjectDto> projects) {
}
