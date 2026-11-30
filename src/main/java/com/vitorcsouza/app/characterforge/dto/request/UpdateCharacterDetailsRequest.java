package com.vitorcsouza.app.characterforge.dto.request;

import com.vitorcsouza.app.characterforge.domain.model.CharacterBackground;
import com.vitorcsouza.app.characterforge.domain.model.CharacterClass;
import com.vitorcsouza.app.characterforge.domain.model.CharacterSpecies;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateCharacterDetailsRequest(
        @NotBlank(message = "Character name cannot be null or blank")
        @Size(max = 100, message = "Character name cannot exceed 100 characters")
        String name,

        @NotNull(message = "Character species cannot be null")
        CharacterSpecies species,

        @NotNull(message = "Character class cannot be null")
        CharacterClass characterClass,

        @NotNull(message = "Character background cannot be null")
        CharacterBackground background
) {
}
