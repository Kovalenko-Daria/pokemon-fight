package ru.kovalenko.pokemon_fight.model;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameDataDTO {
    private GameDTO game;
    private List<GamePokemonDTO> gamePokemons;
}
