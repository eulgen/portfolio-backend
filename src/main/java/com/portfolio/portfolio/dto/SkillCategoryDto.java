package com.portfolio.portfolio.dto;

import com.portfolio.portfolio.entity.SkillCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Les technologies (skills) sont en lecture seule ici : elles ont leurs propres routes. */
public record SkillCategoryDto(
        String id,
        @NotBlank @Size(max = 255) String title,
        @NotNull String description,
        @NotNull @Size(max = 255) String icon,
        List<SkillDto> skills) {

    public static SkillCategoryDto from(SkillCategory c) {
        return new SkillCategoryDto(c.getId().toString(), c.getTitle(), c.getDescription(), c.getIcon(),
                c.getSkills().stream().map(SkillDto::from).toList());
    }
}
