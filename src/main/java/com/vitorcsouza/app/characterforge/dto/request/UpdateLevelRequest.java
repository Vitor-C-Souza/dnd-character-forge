package com.vitorcsouza.app.characterforge.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateLevelRequest(
        @NotNull(message = "Level is required")
        @Min(value = 1, message = "Character level must be between 1 and 20")
        @Max(value = 20, message = "Character level must be between 1 and 20")
        Integer level
) {
}
