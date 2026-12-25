package com.portfolio.portfolio.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.portfolio.portfolio.dto.ExperienceDto;
import com.portfolio.portfolio.service.ExperienceService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Expérience")
@RestController
@RequestMapping("/api/admin/experiences")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearer")
public class ExperienceController {

    private final ExperienceService service;

    @Operation(summary = "Ajouter une expérience", description = "La fin est ignorée si le poste est en cours.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExperienceDto create(@Valid @RequestBody ExperienceDto dto) {
        return service.create(dto);
    }

    @Operation(summary = "Modifier une expérience")
    @PutMapping("/{id}")
    public ExperienceDto update(@PathVariable UUID id, @Valid @RequestBody ExperienceDto dto) {
        return service.update(id, dto);
    }

    @Operation(summary = "Supprimer une expérience")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
