package ru.kovalenko.pokemon_fight.services;

import ru.kovalenko.pokemon_fight.exceptions.InvalidDataException;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.model.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service with business logic of the player.
 *
 * @author da.d.kovalenko
 */
public interface PlayerService {

    /**
     * Const for player start coin amount after registration.
     */
    public static final Integer START_COIN_AMT = 1000;
    /**
     * Const for player start score after registration.
     */
    public static final Integer START_SCORE = 0;
    /**
     * Const for player start level after registration.
     */
    public static final Integer START_PLAYER_LEVEL = 1;
    /**
     * Const for limit in returning player top.
     */
    public static final Integer DEFAULT_LIMIT = 10;
    /**
     * Const for offset in returning player top.
     */
    public static final Integer DEFAULT_OFFSET = 0;
    /**
     * Const for statuses in which game is active.
     */
    public static final List<GameStatus> CURRENT_GAME_STATUS = List.of(GameStatus.NEW, GameStatus.IN_PROGRESS);

    /**
     * Handles entering account by nickname.
     * @param playerDTO data including nickname of player
     */
    Optional<PlayerDTO> getPlayerByNickname(PlayerDTO playerDTO);

    /**
     * Handles returning info about player.
     * @param playerId identifier of the player
     */
    Optional<PlayerDTO> getPlayerById(UUID playerId) throws NotFoundException;

    /**
     * Handles registering account by nickname.
     * @param playerDTO data including nickname of player
     */
    PlayerDTO postPlayer(PlayerDTO playerDTO) throws InvalidDataException, NotFoundException;

    /**
     * Handles returning list of player pokemons.
     * @param playerId identifier of the player
     */
    List<PlayerPokemonDTO>  getPlayerPokemons(UUID playerId) throws NotFoundException;

    /**
     * Handles returning list of player skills.
     * @param playerId identifier of the player
     */
    List<PlayerSkillDTO>  getPlayerSkills(UUID playerId) throws NotFoundException;

    /**
     * Handles returning list of top players.
     * @param limit amount of players in the list
     * @param offset amount of the players which are skipped
     */
    List<PlayerTopDTO> getPlayerTop(Integer limit, Integer offset);

    /**
     * Handles changing name of player pokemon.
     * @param playerPokemonDTO data including new name of player pokemon
     */
    List<PlayerPokemonDTO> changePlayerPokemon(PlayerPokemonDTO playerPokemonDTO) throws NotFoundException;

    /**
     * Handles returning list of player active games.
     * @param playerId identifier of the player
     */
    List<GameDTO> getPlayerCurrentGames(UUID playerId) throws NotFoundException;
}
