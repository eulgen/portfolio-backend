package com.portfolio.portfolio.dto;

import com.portfolio.portfolio.entity.Skill;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SkillDto(
        String id,
        @NotBlank @Size(max = 255) String name,
        @NotNull @Size(max = 255) String icon,
        boolean highlight) {

    public static SkillDto from(Skill s) {
        return new SkillDto(s.getId().toString(), s.getName(), s.getIcon(), s.isHighlight());
    }
}
