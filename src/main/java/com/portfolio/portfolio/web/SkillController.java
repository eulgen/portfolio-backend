package com.portfolio.portfolio.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.portfolio.portfolio.dto.*;
import com.portfolio.portfolio.service.SkillService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Langages & Frameworks")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearer")
public class SkillController {

    private final SkillService service;

    @Operation(summary = "Créer une catégorie")
    @PostMapping("/skill-categories")
    @ResponseStatus(HttpStatus.CREATED)
    public SkillCategoryDto createCategory(@Valid @RequestBody SkillCategoryDto dto) {
        return service.createCategory(dto);
    }

    @Operation(summary = "Modifier une catégorie")
    @PutMapping("/skill-categories/{id}")
    public SkillCategoryDto updateCategory(@PathVariable UUID id, @Valid @RequestBody SkillCategoryDto dto) {
        return service.updateCategory(id, dto);
    }

    @Operation(summary = "Supprimer une catégorie", description = "Supprime aussi ses technologies.")
    @DeleteMapping("/skill-categories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable UUID id) {
        service.deleteCategory(id);
    }

    @Operation(summary = "Réordonner les catégories", description = "La liste doit contenir chaque identifiant une seule fois.")
    @PutMapping("/skill-categories/order")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reorder(@Valid @RequestBody CategoryOrderRequest request) {
        service.reorder(request.ids());
    }

    @Operation(summary = "Ajouter une technologie")
    @PostMapping("/skill-categories/{categoryId}/skills")
    @ResponseStatus(HttpStatus.CREATED)
    public SkillDto createSkill(@PathVariable UUID categoryId, @Valid @RequestBody SkillDto dto) {
        return service.createSkill(categoryId, dto);
    }

    @Operation(summary = "Modifier une technologie")
    @PutMapping("/skills/{id}")
    public SkillDto updateSkill(@PathVariable UUID id, @Valid @RequestBody SkillDto dto) {
        return service.updateSkill(id, dto);
    }

    @Operation(summary = "Supprimer une technologie")
    @DeleteMapping("/skills/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSkill(@PathVariable UUID id) {
        service.deleteSkill(id);
    }
}
