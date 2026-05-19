package ru.kovalenko.pokemon_fight.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PlayerEnterGameDTO {
    private UUID playerId;
    private UUID gameId;
    private Set<UUID> playerPokemonIds;
}
