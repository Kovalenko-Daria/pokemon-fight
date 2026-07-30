package ru.kovalenko.pokemon_fight.model;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StoryLevelActionDTO {

    @NotNull
    private UUID storyLevelProgressId;

    @NotNull
    private UUID attackPlayerPokemonId;

    @NotNull
    private UUID attackSkillId;

    @NotNull
    private UUID defensePlayerPokemonId;

    @NotNull
    private GameActionMode actionMode;
}
