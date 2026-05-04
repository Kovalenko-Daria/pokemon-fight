package ru.kovalenko.pokemon_fight.model;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameDataWSDTO extends WSDTO {
    private GameDTO game;
    private List<GamePokemonDTO> gamePokemons;
}
