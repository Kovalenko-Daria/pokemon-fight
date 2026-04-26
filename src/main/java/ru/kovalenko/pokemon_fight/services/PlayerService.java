package ru.kovalenko.pokemon_fight.services;

import ru.kovalenko.pokemon_fight.exceptions.InvalidDataException;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.model.PlayerDTO;
import ru.kovalenko.pokemon_fight.model.PlayerPokemonDTO;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlayerService {

    Optional<PlayerDTO> getPlayerByNickname(PlayerDTO playerDTO);

    Optional<PlayerDTO> getPlayerById(UUID playerId);

    PlayerDTO postPlayer(PlayerDTO playerDTO) throws InvalidDataException;

    List<PlayerPokemonDTO>  buyPokemon (UUID playerId, UUID pokemonId) throws NotFoundException;

    List<PlayerPokemonDTO>  getPlayerPokemons (UUID playerId) throws NotFoundException;
}
