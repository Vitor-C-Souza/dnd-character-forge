package com.vitorcsouza.app.characterforge.domain.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.util.Objects;

@Entity
@Table(name = "tb_characters")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@SQLDelete(sql = "UPDATE tb_characters SET deleted_at = CURRENT_TIMESTAMP, updated_at = CURRENT_TIMESTAMP, version = version + 1 WHERE id = ? AND version = ?")
@SQLRestriction("deleted_at IS NULL")
public class Character extends BaseEntity {
    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private CharacterSpecies species;

    @Enumerated(EnumType.STRING)
    @Column(name = "character_class", nullable = false, length = 30)
    private CharacterClass characterClass;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 80)
    private CharacterBackground background;

    @Column(name = "level", columnDefinition = "SMALLINT", nullable = false)
    private Integer level;

    @Column(name = "strength", columnDefinition = "SMALLINT", nullable = false)
    private Integer strength;

    @Column(name = "dexterity", columnDefinition = "SMALLINT", nullable = false)
    private Integer dexterity;

    @Column(name = "constitution", columnDefinition = "SMALLINT", nullable = false)
    private Integer constitution;

    @Column(name = "intelligence", columnDefinition = "SMALLINT", nullable = false)
    private Integer intelligence;

    @Column(name = "wisdom", columnDefinition = "SMALLINT", nullable = false)
    private Integer wisdom;

    @Column(name = "charisma", columnDefinition = "SMALLINT", nullable = false)
    private Integer charisma;

    public Character(
            String name,
            CharacterSpecies species,
            CharacterClass characterClass,
            CharacterBackground background,
            AbilityScores scores
    ) {

        this.name = validateAndNormalizeName(name);

        this.species = Objects.requireNonNull(
                species, "Character species cannot be null"
        );

        this.characterClass = Objects.requireNonNull(
                characterClass, "Character class cannot be null"
        );

        this.background = Objects.requireNonNull(
                background, "Character background cannot be null"
        );

        this.level = 1;

        updateAbilityScores(scores);
    }

    private static String validateAndNormalizeName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Character name cannot be null or blank"
            );
        }

        String trimmedName = name.trim();

        if (trimmedName.length() > 100) {
            throw new IllegalArgumentException(
                    "Character name cannot exceed 100 characters"
            );
        }

        return trimmedName;
    }

    public AbilityScores getAbilityScores() {
        return new AbilityScores(strength, dexterity, constitution, intelligence, wisdom, charisma);
    }

    public void updateAbilityScores(AbilityScores scores) {
        Objects.requireNonNull(scores, "AbilityScores cannot be null");

        this.strength = scores.strength();
        this.dexterity = scores.dexterity();
        this.constitution = scores.constitution();
        this.intelligence = scores.intelligence();
        this.wisdom = scores.wisdom();
        this.charisma = scores.charisma();
    }

    public int getProficiencyBonus() {
        return ProficiencyBonus.calculate(level);
    }

    public void updateLevel(int level) {
        if (level < 1 || level > 20) {
            throw new IllegalArgumentException(
                    "Character level must be between 1 and 20"
            );
        }

        this.level = level;
    }

    public void updateDetails(
            String name,
            CharacterSpecies species,
            CharacterClass characterClass,
            CharacterBackground background
    ) {
        String normalizedName = validateAndNormalizeName(name);
        CharacterSpecies validSpecies = Objects.requireNonNull(
                species, "Character species cannot be null"
        );
        CharacterClass validCharacterClass = Objects.requireNonNull(
                characterClass, "Character class cannot be null"
        );
        CharacterBackground validBackground = Objects.requireNonNull(
                background, "Character background cannot be null"
        );

        this.name = normalizedName;
        this.species = validSpecies;
        this.characterClass = validCharacterClass;
        this.background = validBackground;
    }
}