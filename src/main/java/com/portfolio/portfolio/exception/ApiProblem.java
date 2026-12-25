package com.portfolio.portfolio.exception;

import java.time.Instant;
import java.util.List;

/** Forme des réponses d'erreur (ProblemDetail, RFC 9457), utilisée par la documentation. */
public record ApiProblem(
        String title,
        int status,
        String detail,
        String instance,
        ErrorCode code,
        Instant timestamp,
        List<FieldViolation> errors) {
}
