package com.portfolio.portfolio.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.portfolio.portfolio.dto.PortfolioDto;
import com.portfolio.portfolio.service.PortfolioService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Portfolio")
@RestController
@RequiredArgsConstructor
public class PortfolioController {

    private final PortfolioService service;

    @Operation(summary = "Tout le contenu du portfolio", description = "Route publique.")
    @GetMapping("/api/portfolio")
    public PortfolioDto get() {
        return service.get();
    }
}
