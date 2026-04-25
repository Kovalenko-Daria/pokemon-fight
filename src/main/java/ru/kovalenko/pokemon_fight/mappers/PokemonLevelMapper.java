package ru.kovalenko.pokemon_fight.mappers;

import ru.kovalenko.pokemon_fight.entities.PokemonLevel;
import ru.kovalenko.pokemon_fight.model.PokemonLevelDTO;

public interface PokemonLevelMapper {

    PokemonLevel pokemonLevelDTOToPokemonLevel(PokemonLevelDTO pokemonLevelDTO);

    PokemonLevelDTO pokemonLevelToPokemonLevelDTO(PokemonLevel pokemonLevel);
}
