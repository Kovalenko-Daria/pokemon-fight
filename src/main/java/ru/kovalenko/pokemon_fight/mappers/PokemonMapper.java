package ru.kovalenko.pokemon_fight.mappers;

import ru.kovalenko.pokemon_fight.entities.Pokemon;
import ru.kovalenko.pokemon_fight.model.PokemonDTO;

public interface PokemonMapper {

    PokemonDTO pokemonToPokemonDTO(Pokemon pokemon);
}
