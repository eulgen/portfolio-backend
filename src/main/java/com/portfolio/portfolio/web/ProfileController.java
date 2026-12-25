package com.portfolio.portfolio.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.portfolio.portfolio.dto.ProfileDto;
import com.portfolio.portfolio.service.ProfileService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Profil")
@RestController
@RequestMapping("/api/admin/profile")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearer")
public class ProfileController {

    private final ProfileService service;

    @Operation(summary = "Enregistrer le profil", description = "Remplace aussi la liste des réseaux sociaux.")
    @PutMapping
    public ProfileDto update(@Valid @RequestBody ProfileDto dto) {
        return service.update(dto);
    }
}
