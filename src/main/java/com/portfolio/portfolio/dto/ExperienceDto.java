package com.portfolio.portfolio.dto;

import com.portfolio.portfolio.entity.Experience;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.YearMonth;

public record ExperienceDto(
        String id,
        @NotBlank @Size(max = 255) String position,
        @NotBlank @Size(max = 255) String company,
        @NotNull String url,
        @NotNull String logo,
        @NotNull @Size(max = 255) String color,
        @NotNull @Schema(type = "string", example = "2025-01") YearMonth start,
        @Schema(type = "string", example = "2025-06", nullable = true) YearMonth end,
        boolean current) {

    public static ExperienceDto from(Experience e) {
        return new ExperienceDto(e.getId().toString(), e.getPosition(), e.getCompany(), e.getUrl(), e.getLogo(),
                e.getColor(), e.getStart(), e.getEnd(), e.isCurrent());
    }
}
