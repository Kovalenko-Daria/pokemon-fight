package ru.kovalenko.pokemon_fight.model;


import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class GameDataDTO {
    private GameDTO game;
    private List<GamePokemonDTO> gamePokemons;
}
