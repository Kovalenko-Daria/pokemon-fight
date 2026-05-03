package ru.kovalenko.pokemon_fight.services;

import ru.kovalenko.pokemon_fight.exceptions.InvalidDataException;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.model.PlayerDTO;
import ru.kovalenko.pokemon_fight.model.PlayerPokemonDTO;
import ru.kovalenko.pokemon_fight.model.PlayerSkillDTO;
import ru.kovalenko.pokemon_fight.model.PlayerTopDTO;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlayerService {

    public static final Integer START_COIN_AMT = 100;
    public static final Integer START_SCORE = 0;
    public static final Integer START_PLAYER_LEVEL = 1;
    public static final Integer DEFAULT_LIMIT = 10;
    public static final Integer DEFAULT_OFFSET = 0;

    Optional<PlayerDTO> getPlayerByNickname(PlayerDTO playerDTO);

    Optional<PlayerDTO> getPlayerById(UUID playerId);

    PlayerDTO postPlayer(PlayerDTO playerDTO) throws InvalidDataException;

    List<PlayerPokemonDTO>  getPlayerPokemons(UUID playerId) throws NotFoundException;

    List<PlayerSkillDTO>  getPlayerSkills(UUID playerId) throws NotFoundException;

    List<PlayerTopDTO> getPlayerTop(Integer limit, Integer offset);

    List<PlayerPokemonDTO>  changePlayerPokemon(PlayerPokemonDTO playerPokemonDTO) throws NotFoundException;
}
