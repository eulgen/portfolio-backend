package com.portfolio.portfolio.exception;

import org.springframework.http.HttpStatus;

/** Codes d'erreur stables, destinés au front, avec leur statut HTTP et leur message par défaut. */
public enum ErrorCode {

    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "Certains champs sont invalides"),
    BAD_REQUEST(HttpStatus.BAD_REQUEST, "Requête invalide"),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "Authentification requise ou jeton invalide"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "Accès refusé"),
    NOT_FOUND(HttpStatus.NOT_FOUND, "Ressource introuvable"),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "Méthode HTTP non autorisée"),
    NOT_ACCEPTABLE(HttpStatus.NOT_ACCEPTABLE, "Format de réponse non disponible"),
    CONFLICT(HttpStatus.CONFLICT, "Conflit avec l'état actuel des données"),
    PAYLOAD_TOO_LARGE(HttpStatus.CONTENT_TOO_LARGE, "Fichier ou requête trop volumineux"),
    UNSUPPORTED_MEDIA_TYPE(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Type de contenu non pris en charge"),
    TOO_MANY_REQUESTS(HttpStatus.TOO_MANY_REQUESTS, "Trop de requêtes"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur"),
    SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "Service temporairement indisponible");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public HttpStatus status() {
        return status;
    }

    public String message() {
        return message;
    }

    public static ErrorCode fromStatus(int status) {
        for (ErrorCode code : values()) {
            if (code != VALIDATION_ERROR && code.status.value() == status) {
                return code;
            }
        }
        return status < 500 ? BAD_REQUEST : INTERNAL_ERROR;
    }
}
