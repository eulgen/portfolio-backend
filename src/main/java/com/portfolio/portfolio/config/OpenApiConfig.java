package com.portfolio.portfolio.config;

import com.portfolio.portfolio.exception.ApiProblem;
import com.portfolio.portfolio.exception.ErrorCode;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import java.util.ArrayList;
import java.util.List;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenApiCustomizer errorResponses() {
        return api -> {
            api.setInfo(new Info().title("API Portfolio").version("1")
                    .description("Les erreurs sont au format ProblemDetail (application/problem+json)."));
            ModelConverters.getInstance().readAll(ApiProblem.class).forEach(api.getComponents()::addSchemas);
            api.getPaths().forEach((path, item) ->
                    item.readOperationsMap().forEach((method, operation) -> document(path, method, operation)));
        };
    }

    private void document(String path, PathItem.HttpMethod method, Operation operation) {
        boolean admin = path.startsWith("/api/admin/");
        boolean write = method != PathItem.HttpMethod.GET;
        boolean body = operation.getRequestBody() != null;
        boolean id = path.contains("{");

        List<ErrorCode> codes = new ArrayList<>();
        if (body || id) {
            codes.add(ErrorCode.BAD_REQUEST);
        }
        if (admin || path.equals("/api/auth/me") || path.equals("/api/auth/login") || path.equals("/api/auth/refresh")) {
            codes.add(ErrorCode.UNAUTHORIZED);
        }
        if (id) {
            codes.add(ErrorCode.NOT_FOUND);
        }
        if (admin && write) {
            codes.add(ErrorCode.CONFLICT);
        }
        if (body) {
            codes.add(ErrorCode.PAYLOAD_TOO_LARGE);
            codes.add(ErrorCode.UNSUPPORTED_MEDIA_TYPE);
        }
        if (path.equals("/api/contact")) {
            codes.add(ErrorCode.TOO_MANY_REQUESTS);
        }
        codes.add(ErrorCode.INTERNAL_ERROR);
        codes.add(ErrorCode.SERVICE_UNAVAILABLE);

        Content content = new Content().addMediaType("application/problem+json",
                new MediaType().schema(new Schema<>().$ref("#/components/schemas/ApiProblem")));
        codes.forEach(code -> operation.getResponses().addApiResponse(
                String.valueOf(code.status().value()),
                new ApiResponse().description(code.message()).content(content)));
    }
}
