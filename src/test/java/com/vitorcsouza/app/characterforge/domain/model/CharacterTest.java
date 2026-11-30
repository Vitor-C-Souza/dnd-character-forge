package com.vitorcsouza.app.characterforge.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CharacterTest {

    private Character createSampleCharacter() {
        AbilityScores scores = new AbilityScores(15, 14, 13, 12, 10, 8);
        return new Character(
                "Aragorn",
                CharacterSpecies.HUMAN,
                CharacterClass.FIGHTER,
                CharacterBackground.SOLDIER,
                scores
        );
    }

    @Test
    @DisplayName("Should return proficiency bonus 2 for a newly created level 1 character")
    void shouldReturnProficiencyBonusForLevel1Character() {
        AbilityScores dummyScores = new AbilityScores(10, 10, 10, 10, 10, 10);

        Character character = new Character(
                "Hero",
                CharacterSpecies.HUMAN,
                CharacterClass.FIGHTER,
                CharacterBackground.SOLDIER,
                dummyScores
        );

        assertThat(character.getLevel()).isEqualTo(1);
        assertThat(character.getProficiencyBonus()).isEqualTo(2);
    }

    @ParameterizedTest
    @CsvSource({
            "1, 2",
            "4, 2",
            "5, 3",
            "8, 3",
            "9, 4",
            "12, 4",
            "13, 5",
            "16, 5",
            "17, 6",
            "20, 6"
    })
    void shouldUpdateLevelAndDeriveProficiencyBonus(int targetLevel, int expectedBonus) {
        Character character = createSampleCharacter();

        character.updateLevel(targetLevel);

        assertEquals(targetLevel, character.getLevel());
        assertEquals(expectedBonus, character.getProficiencyBonus());
    }

    @ParameterizedTest
    @ValueSource(ints = {-5, -1, 0, 21, 99})
    void shouldRejectLevelOutsideValidRangeAndKeepCurrentLevel(int invalidLevel) {
        Character character = createSampleCharacter();
        character.updateLevel(5);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> character.updateLevel(invalidLevel)
        );

        assertEquals("Character level must be between 1 and 20", exception.getMessage());
        assertEquals(5, character.getLevel());
        assertEquals(3, character.getProficiencyBonus());
    }

    @Test
    void shouldUpdateBasicDetailsAndPreserveLevelAndAbilityScores() {
        Character character = createSampleCharacter();
        character.updateLevel(5);
        character.updateAbilityScores(new AbilityScores(18, 14, 16, 10, 12, 8));

        character.updateDetails(
                "  Thorin, o Bravo  ",
                CharacterSpecies.DWARF,
                CharacterClass.PALADIN,
                CharacterBackground.SOLDIER
        );

        assertEquals("Thorin, o Bravo", character.getName());
        assertEquals(CharacterSpecies.DWARF, character.getSpecies());
        assertEquals(CharacterClass.PALADIN, character.getCharacterClass());
        assertEquals(CharacterBackground.SOLDIER, character.getBackground());
        assertEquals(5, character.getLevel());
        assertEquals(3, character.getProficiencyBonus());
        assertEquals(new AbilityScores(18, 14, 16, 10, 12, 8), character.getAbilityScores());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void shouldRejectBlankNameWhenUpdatingDetails(String blankName) {
        Character character = createSampleCharacter();
        String originalName = character.getName();

        assertThrows(
                IllegalArgumentException.class,
                () -> character.updateDetails(
                        blankName,
                        CharacterSpecies.DWARF,
                        CharacterClass.PALADIN,
                        CharacterBackground.SOLDIER
                )
        );
        assertEquals(originalName, character.getName());
    }

    @Test
    void shouldRejectNameLongerThanHundredCharactersWhenUpdatingDetails() {
        Character character = createSampleCharacter();
        String tooLongName = "A".repeat(101);

        assertThrows(
                IllegalArgumentException.class,
                () -> character.updateDetails(
                        tooLongName,
                        CharacterSpecies.DWARF,
                        CharacterClass.PALADIN,
                        CharacterBackground.SOLDIER
                )
        );
    }

    @Test
    void shouldRejectNullEnumWhenUpdatingDetails() {
        Character character = createSampleCharacter();

        assertThrows(
                NullPointerException.class,
                () -> character.updateDetails(
                        "Thorin",
                        null,
                        CharacterClass.PALADIN,
                        CharacterBackground.SOLDIER
                )
        );
    }
}