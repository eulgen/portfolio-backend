package com.portfolio.portfolio.web;

import com.portfolio.portfolio.contact.ContactService;
import com.portfolio.portfolio.dto.ContactRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Contact")
@RestController
@RequestMapping("/api/contact")
@RequiredArgsConstructor
public class ContactController {

    private final ContactService contact;

    @Operation(summary = "Envoyer un message", description = "Public, sans jeton. Limité à 3 envois par visiteur en 10 minutes et 50 par jour au total (429). Le champ website est un champ piège à laisser vide. 503 si l'email n'a pas pu être envoyé ; le message reste enregistré.")
    @ApiResponse(responseCode = "204", description = "Message envoyé")
    @PostMapping
    public ResponseEntity<Void> send(@Valid @RequestBody ContactRequest request, HttpServletRequest http) {
        // derrière les relais, l'adresse du visiteur est la première de X-Forwarded-For
        String forwarded = http.getHeader("X-Forwarded-For");
        String visitor = forwarded != null ? forwarded.split(",")[0].strip() : http.getRemoteAddr();
        contact.receive(request, visitor);
        return ResponseEntity.noContent().build();
    }
}
