package com.portfolio.portfolio.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Formulaire de contact. "website" est un champ piège, invisible sur le site :
 * seul un robot le remplit.
 */
public record ContactRequest(
        @NotBlank @Size(max = 100) String fullName,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(max = 150) String subject,
        @NotBlank @Size(max = 5000) String message,
        String website) {
}
