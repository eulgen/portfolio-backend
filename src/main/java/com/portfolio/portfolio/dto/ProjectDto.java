package com.portfolio.portfolio.dto;

import com.portfolio.portfolio.entity.Project;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.YearMonth;
import java.util.List;

public record ProjectDto(
        String id,
        @NotBlank @Size(max = 255) String title,
        @NotBlank String description,
        @NotNull String image,
        @NotBlank @Size(max = 255) String category,
        @NotNull List<@NotBlank @Size(max = 255) String> tags,
        @NotNull String github,
        @NotNull String demo,
        @NotNull @Size(max = 255) String platform,
        @NotNull @Schema(type = "string", example = "2025-01") YearMonth start,
        @Schema(type = "string", example = "2025-06", nullable = true) YearMonth end) {

    public static ProjectDto from(Project p) {
        return new ProjectDto(p.getId().toString(), p.getTitle(), p.getDescription(), p.getImage(),
                p.getCategory(), List.copyOf(p.getTags()), p.getGithub(), p.getDemo(), p.getPlatform(),
                p.getStart(), p.getEnd());
    }
}
