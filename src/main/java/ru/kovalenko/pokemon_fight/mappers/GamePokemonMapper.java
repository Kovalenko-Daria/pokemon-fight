package ru.kovalenko.pokemon_fight.mappers;

import ru.kovalenko.pokemon_fight.entities.GamePokemon;
import ru.kovalenko.pokemon_fight.model.GamePokemonDTO;

public interface GamePokemonMapper {

    GamePokemon gamePokemonDTOToGamePokemon(GamePokemonDTO gamePokemonDTO);
    GamePokemonDTO gamePokemonToGamePokemonDTO(GamePokemon gamePokemon);
}
