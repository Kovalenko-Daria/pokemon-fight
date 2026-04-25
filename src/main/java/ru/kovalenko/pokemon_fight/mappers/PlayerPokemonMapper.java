package ru.kovalenko.pokemon_fight.mappers;

import ru.kovalenko.pokemon_fight.entities.PlayerPokemon;
import ru.kovalenko.pokemon_fight.model.PlayerPokemonDTO;

public interface PlayerPokemonMapper {

    PlayerPokemon playerPokemonDTOToPlayerPokemon(PlayerPokemonDTO playerPokemonDTO);

    PlayerPokemonDTO playerPokemonToPlayerPokemonDTO(PlayerPokemon playerPokemon);
}
