package ru.kovalenko.pokemon_fight.model;

import jakarta.validation.constraints.NotEmpty;
import lombok.Builder;
import lombok.Data;

import java.util.Set;
import java.util.UUID;

@Data
@Builder
public class StoryLevelStartDTO {

    @NotEmpty
    private Set<UUID> playerPokemonIds;
}
