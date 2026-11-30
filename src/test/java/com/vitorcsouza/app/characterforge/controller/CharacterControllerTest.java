package com.vitorcsouza.app.characterforge.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vitorcsouza.app.characterforge.domain.model.CharacterBackground;
import com.vitorcsouza.app.characterforge.domain.model.CharacterClass;
import com.vitorcsouza.app.characterforge.domain.model.CharacterSpecies;
import com.vitorcsouza.app.characterforge.dto.request.AbilityScoresRequest;
import com.vitorcsouza.app.characterforge.dto.request.CreateCharacterRequest;
import com.vitorcsouza.app.characterforge.dto.request.UpdateCharacterDetailsRequest;
import com.vitorcsouza.app.characterforge.dto.request.UpdateLevelRequest;
import com.vitorcsouza.app.characterforge.dto.response.CharacterResponse;
import com.vitorcsouza.app.characterforge.service.CharacterApplicationService;
import com.vitorcsouza.app.characterforge.service.strategy.AttributeGenerationMode;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CharacterController.class)
class CharacterControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CharacterApplicationService characterApplicationService;

    @Test
    void shouldCreateCharacterSuccessfully() throws Exception {
        UUID id = UUID.randomUUID();
        CreateCharacterRequest request = new CreateCharacterRequest("Arthas", CharacterSpecies.HUMAN, CharacterClass.PALADIN, CharacterBackground.SOLDIER, AttributeGenerationMode.STANDARD_ARRAY, new AbilityScoresRequest(15, 14, 13, 12, 10, 8));

        CharacterResponse response = new CharacterResponse(id, "Arthas", CharacterSpecies.HUMAN, CharacterClass.PALADIN, CharacterBackground.SOLDIER, 1, 2, new CharacterResponse.AbilityScoresResponse(15, 14, 13, 12, 10, 8), Instant.now(), Instant.now());

        given(characterApplicationService.createCharacter(any(CreateCharacterRequest.class))).willReturn(response);

        mockMvc.perform(post("/api/v1/characters").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request))).andExpect(status().isCreated()).andExpect(header().exists("Location")).andExpect(jsonPath("$.id").value(id.toString())).andExpect(jsonPath("$.name").value("Arthas")).andExpect(jsonPath("$.level").value(1));
    }

    @Test
    void shouldReturnBadRequestWhenCreatingCharacterWithInvalidData() throws Exception {
        CreateCharacterRequest request = new CreateCharacterRequest("", // Nome vazio viola @NotBlank
                null, null, null, null, null);

        mockMvc.perform(post("/api/v1/characters").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value("Validation Failed"));
    }

    @Test
    void shouldFindAllCharactersSuccessfully() throws Exception {
        UUID id = UUID.randomUUID();
        CharacterResponse response = new CharacterResponse(id, "Arthas", CharacterSpecies.HUMAN, CharacterClass.PALADIN, CharacterBackground.SOLDIER, 1, 2, new CharacterResponse.AbilityScoresResponse(15, 14, 13, 12, 10, 8), Instant.now(), Instant.now());

        given(characterApplicationService.findAllCharacters()).willReturn(List.of(response));

        mockMvc.perform(get("/api/v1/characters")).andExpect(status().isOk()).andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(1))).andExpect(jsonPath("$[0].id").value(id.toString())).andExpect(jsonPath("$[0].name").value("Arthas"));
    }

    @Test
    void shouldFindCharacterByIdSuccessfully() throws Exception {
        UUID id = UUID.randomUUID();
        CharacterResponse response = new CharacterResponse(id, "Arthas", CharacterSpecies.HUMAN, CharacterClass.PALADIN, CharacterBackground.SOLDIER, 1, 2, new CharacterResponse.AbilityScoresResponse(15, 14, 13, 12, 10, 8), Instant.now(), Instant.now());

        given(characterApplicationService.findById(id)).willReturn(response);

        mockMvc.perform(get("/api/v1/characters/{id}", id)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id.toString())).andExpect(jsonPath("$.name").value("Arthas"));
    }

    @Test
    void shouldReturnNotFoundWhenCharacterDoesNotExist() throws Exception {
        UUID id = UUID.randomUUID();
        given(characterApplicationService.findById(id)).willThrow(new EntityNotFoundException("Character not found with id: " + id));

        mockMvc.perform(get("/api/v1/characters/{id}", id)).andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    void shouldUpdateAbilityScoresSuccessfully() throws Exception {
        UUID id = UUID.randomUUID();
        AbilityScoresRequest request = new AbilityScoresRequest(16, 14, 13, 12, 10, 8);
        CharacterResponse response = new CharacterResponse(id, "Arthas", CharacterSpecies.HUMAN, CharacterClass.PALADIN, CharacterBackground.SOLDIER, 1, 2, new CharacterResponse.AbilityScoresResponse(16, 14, 13, 12, 10, 8), Instant.now(), Instant.now());

        given(characterApplicationService.updateAbilityScores(eq(id), any(AbilityScoresRequest.class))).willReturn(response);

        mockMvc.perform(patch("/api/v1/characters/{id}/ability-scores", id).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request))).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id.toString())).andExpect(jsonPath("$.abilityScores.strength").value(16));
    }

    @Test
    void shouldReturnConflictWhenOptimisticLockingFails() throws Exception {
        UUID id = UUID.randomUUID();
        AbilityScoresRequest request = new AbilityScoresRequest(16, 14, 13, 12, 10, 8);

        given(characterApplicationService.updateAbilityScores(eq(id), any(AbilityScoresRequest.class))).willThrow(new OptimisticLockingFailureException("Optimistic lock conflict"));

        mockMvc.perform(patch("/api/v1/characters/{id}/ability-scores", id).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request))).andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("Resource Conflict"));
    }

    @Test
    void shouldDeleteCharacterSuccessfully() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/characters/{id}", id)).andExpect(status().isNoContent());

        verify(characterApplicationService).softDelete(id);
    }

    @Test
    void shouldReturnBadRequestWhenUpdatingAbilityScoresWithInvalidData() throws Exception {
        UUID id = UUID.randomUUID();
        String invalidJson = """
                {
                  "strength": 31,
                  "dexterity": 14,
                  "constitution": 13,
                  "intelligence": 12,
                  "wisdom": 10,
                  "charisma": 0
                }
                """;

        mockMvc.perform(patch("/api/v1/characters/{id}/ability-scores", id).contentType(MediaType.APPLICATION_JSON).content(invalidJson)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value("Validation Failed"));

        verifyNoInteractions(characterApplicationService);
    }

    @Test
    void shouldReturnBadRequestWhenUpdatingAbilityScoresWithMissingFields() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(patch("/api/v1/characters/{id}/ability-scores", id).contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value("Validation Failed"));

        verifyNoInteractions(characterApplicationService);
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingAbilityScoresOfNonExistentCharacter() throws Exception {
        UUID id = UUID.randomUUID();
        AbilityScoresRequest request = new AbilityScoresRequest(16, 14, 13, 12, 10, 8);

        given(characterApplicationService.updateAbilityScores(eq(id), any(AbilityScoresRequest.class))).willThrow(new EntityNotFoundException("Character not found with id: " + id));

        mockMvc.perform(patch("/api/v1/characters/{id}/ability-scores", id).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request))).andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    void shouldReturnNotFoundWhenDeletingNonExistentCharacter() throws Exception {
        UUID id = UUID.randomUUID();

        willThrow(new EntityNotFoundException("Character not found with id: " + id)).given(characterApplicationService).softDelete(id);

        mockMvc.perform(delete("/api/v1/characters/{id}", id)).andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    void shouldCreateCharacterWithPointBuySuccessfully() throws Exception {
        UUID id = UUID.randomUUID();
        CreateCharacterRequest request = new CreateCharacterRequest(
                "Drizzt",
                CharacterSpecies.ELF,
                CharacterClass.RANGER,
                CharacterBackground.GUIDE,
                AttributeGenerationMode.POINT_BUY,
                new AbilityScoresRequest(15, 14, 13, 12, 10, 8)
        );

        CharacterResponse response = new CharacterResponse(
                id,
                "Drizzt",
                CharacterSpecies.ELF,
                CharacterClass.RANGER,
                CharacterBackground.GUIDE,
                1,
                2,
                new CharacterResponse.AbilityScoresResponse(15, 14, 13, 12, 10, 8),
                Instant.now(),
                Instant.now()
        );

        given(characterApplicationService.createCharacter(any(CreateCharacterRequest.class))).willReturn(response);

        mockMvc.perform(post("/api/v1/characters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Drizzt"));
    }

    @Test
    void shouldReturnBadRequestWhenPointBuyRuleIsViolated() throws Exception {
        CreateCharacterRequest request = new CreateCharacterRequest(
                "Drizzt",
                CharacterSpecies.ELF,
                CharacterClass.RANGER,
                CharacterBackground.GUIDE,
                AttributeGenerationMode.POINT_BUY,
                new AbilityScoresRequest(15, 15, 15, 9, 8, 8)
        );

        given(characterApplicationService.createCharacter(any(CreateCharacterRequest.class)))
                .willThrow(new IllegalArgumentException("Point Buy budget exceeded: cost is 28, maximum allowed is 27."));

        mockMvc.perform(post("/api/v1/characters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid Request Argument"));
    }

    @Test
    void shouldReturnBadRequestWhenGenerationModeIsInvalid() throws Exception {
        String invalidModeJson = """
                {
                  "name": "Drizzt",
                  "species": "ELF",
                  "characterClass": "RANGER",
                  "background": "GUIDE",
                  "generationMode": "INVALID_MODE",
                  "abilityScores": {
                    "strength": 15,
                    "dexterity": 14,
                    "constitution": 13,
                    "intelligence": 12,
                    "wisdom": 10,
                    "charisma": 8
                  }
                }
                """;

        mockMvc.perform(post("/api/v1/characters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidModeJson))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(characterApplicationService);
    }

    @Test
    void shouldUpdateCharacterLevelAndReturnUpdatedProficiencyBonus() throws Exception {
        UUID id = UUID.randomUUID();
        CharacterResponse response = new CharacterResponse(
                id,
                "Aragorn",
                CharacterSpecies.HUMAN,
                CharacterClass.FIGHTER,
                CharacterBackground.SOLDIER,
                5,
                3,
                new CharacterResponse.AbilityScoresResponse(15, 14, 13, 12, 10, 8),
                Instant.now(),
                Instant.now()
        );

        given(characterApplicationService.updateLevel(eq(id), any(UpdateLevelRequest.class)))
                .willReturn(response);

        mockMvc.perform(patch("/api/v1/characters/{id}/level", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "level": 5
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.level").value(5))
                .andExpect(jsonPath("$.proficiencyBonus").value(3));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            """
                    {
                      "level": 0
                    }
                    """,
            """
                    {
                      "level": 21
                    }
                    """,
            """
                    {
                      "level": null
                    }
                    """
    })
    void shouldReturnBadRequestWhenLevelIsInvalid(String invalidBody) throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(patch("/api/v1/characters/{id}/level", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"));

        verifyNoInteractions(characterApplicationService);
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingLevelOfNonExistentCharacter() throws Exception {
        UUID id = UUID.randomUUID();

        given(characterApplicationService.updateLevel(eq(id), any(UpdateLevelRequest.class)))
                .willThrow(new EntityNotFoundException("Character not found with id: " + id));

        mockMvc.perform(patch("/api/v1/characters/{id}/level", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "level": 5
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    void shouldUpdateCharacterDetailsSuccessfully() throws Exception {
        UUID id = UUID.randomUUID();
        UpdateCharacterDetailsRequest request = new UpdateCharacterDetailsRequest(
                "Thorin, o Bravo",
                CharacterSpecies.DWARF,
                CharacterClass.PALADIN,
                CharacterBackground.SOLDIER
        );
        CharacterResponse response = new CharacterResponse(
                id,
                "Thorin, o Bravo",
                CharacterSpecies.DWARF,
                CharacterClass.PALADIN,
                CharacterBackground.SOLDIER,
                5,
                3,
                new CharacterResponse.AbilityScoresResponse(18, 14, 16, 10, 12, 8),
                Instant.now(),
                Instant.now()
        );

        given(characterApplicationService.updateDetails(eq(id), any(UpdateCharacterDetailsRequest.class)))
                .willReturn(response);

        mockMvc.perform(put("/api/v1/characters/{id}/details", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Thorin, o Bravo"))
                .andExpect(jsonPath("$.species").value("DWARF"))
                .andExpect(jsonPath("$.characterClass").value("PALADIN"))
                .andExpect(jsonPath("$.background").value("SOLDIER"))
                .andExpect(jsonPath("$.level").value(5))
                .andExpect(jsonPath("$.proficiencyBonus").value(3));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            """
                    {
                      "name": "",
                      "species": "DWARF",
                      "characterClass": "PALADIN",
                      "background": "SOLDIER"
                    }
                    """,
            """
                    {
                      "name": "Thorin",
                      "species": "INVALID_SPECIES",
                      "characterClass": "PALADIN",
                      "background": "SOLDIER"
                    }
                    """,
            """
                    {
                      "name": "Thorin",
                      "species": "DWARF",
                      "characterClass": "INVALID_CLASS",
                      "background": "SOLDIER"
                    }
                    """,
            """
                    {
                      "name": "Thorin",
                      "species": "DWARF",
                      "characterClass": "PALADIN",
                      "background": "INVALID_BG"
                    }
                    """,
            """
                    {
                      "name": "Thorin",
                      "species": "DWARF",
                      "characterClass": "PALADIN"
                    }
                    """
    })
    void shouldReturnBadRequestWhenUpdatingDetailsWithInvalidPayload(String invalidPayload) throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(put("/api/v1/characters/{id}/details", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(characterApplicationService);
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingDetailsOfNonExistentCharacter() throws Exception {
        UUID id = UUID.randomUUID();
        UpdateCharacterDetailsRequest request = new UpdateCharacterDetailsRequest(
                "Thorin, o Bravo",
                CharacterSpecies.DWARF,
                CharacterClass.PALADIN,
                CharacterBackground.SOLDIER
        );

        given(characterApplicationService.updateDetails(eq(id), any(UpdateCharacterDetailsRequest.class)))
                .willThrow(new EntityNotFoundException("Character not found with id: " + id));

        mockMvc.perform(put("/api/v1/characters/{id}/details", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }
}