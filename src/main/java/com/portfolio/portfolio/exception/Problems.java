package com.portfolio.portfolio.exception;

import java.time.Instant;
import java.util.List;
import org.springframework.http.ProblemDetail;

final class Problems {

    private Problems() {
    }

    static ProblemDetail of(ErrorCode code, String detail, List<FieldViolation> errors) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(code.status(), detail);
        fill(problem, code, errors);
        return problem;
    }

    static void fill(ProblemDetail problem, ErrorCode code, List<FieldViolation> errors) {
        problem.setTitle(code.status().getReasonPhrase());
        problem.setProperty("code", code);
        problem.setProperty("timestamp", Instant.now());
        problem.setProperty("errors", errors);
    }
}
