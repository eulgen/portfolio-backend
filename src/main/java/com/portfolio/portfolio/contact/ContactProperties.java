package com.portfolio.portfolio.contact;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * @param brevoApiKey clé API Brevo ; vide : l'envoi est refusé avec un 503
 * @param sender      adresse expéditrice, à valider dans Brevo
 * @param recipient   boîte qui reçoit les messages
 * @param dailyLimit  plafond quotidien, tous visiteurs confondus : protège le quota Brevo
 * @param siteUrl     adresse publique du site, d'où l'email charge son motif de fond ; facultative
 */
@Validated
@ConfigurationProperties("app.contact")
public record ContactProperties(
        String brevoApiKey,
        @NotBlank String brevoUrl,
        @NotBlank String sender,
        @NotBlank String recipient,
        @Min(1) int dailyLimit,
        String siteUrl) {
}
