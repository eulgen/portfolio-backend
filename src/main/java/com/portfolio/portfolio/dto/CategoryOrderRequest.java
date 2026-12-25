package com.portfolio.portfolio.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

public record CategoryOrderRequest(@NotNull List<@NotNull UUID> ids) {
}
