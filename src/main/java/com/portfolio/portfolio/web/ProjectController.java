package com.portfolio.portfolio.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.portfolio.portfolio.dto.ProjectDto;
import com.portfolio.portfolio.service.ProjectService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Projets")
@RestController
@RequestMapping("/api/admin/projects")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearer")
public class ProjectController {

    private final ProjectService service;

    @Operation(summary = "Créer un projet", description = "La plateforme est vidée si la démo est vide.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectDto create(@Valid @RequestBody ProjectDto dto) {
        return service.create(dto);
    }

    @Operation(summary = "Modifier un projet")
    @PutMapping("/{id}")
    public ProjectDto update(@PathVariable UUID id, @Valid @RequestBody ProjectDto dto) {
        return service.update(id, dto);
    }

    @Operation(summary = "Supprimer un projet")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
