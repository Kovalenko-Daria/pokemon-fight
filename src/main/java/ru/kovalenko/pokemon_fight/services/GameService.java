package ru.kovalenko.pokemon_fight.services;

import org.springframework.web.bind.annotation.RestController;
import ru.kovalenko.pokemon_fight.entities.Game;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableItemException;
import ru.kovalenko.pokemon_fight.model.*;

import java.util.UUID;

/**
 * Service with business logic of the game.
 *
 * @author da.d.kovalenko
 */
public interface GameService {
    /**
     * Const for pokemon start hp in new game.
     */
    public static final Integer GAME_POKEMON_HP = 1000;
    /**
     * Const for score upgrade after victory.
     */
    public static final Integer SCORE_WIN = 100;
    /**
     * Const for coin upgrade after victory.
     */
    public static final Integer COIN_WIN = 1000;
    /**
     * Const for game start status.
     */
    public static final GameStatus NEW_GAME_STATUS=GameStatus.NEW;

    /**
     * Handles starting of the game.
     * @param startGameDTO data necessary to start new game
     */
    GameDTO startGame(StartGameDTO startGameDTO) throws NotFoundException;

    /**
     * Handles returning info about the game.
     * @param gameId identifier of the game
     */
    GameDataWSDTO getGameData(UUID gameId) throws NotFoundException;

    /**
     * Handles creating move of computer in the game.
     * @param gameId identifier of the game
     */
    GameActionDTO createMoveComputer(UUID gameId) throws NotFoundException;

    /**
     * Handles registring move of player in the game.
     * @param playerGameActionDTO data describing move
     */
    GameDataWSDTO movePlayer(GameActionDTO playerGameActionDTO) throws NotFoundException, UnavailableItemException;

    /**
     * Handles registring move of computer in the game.
     * @param playerGameActionDTO data describing move
     */
    GameDataWSDTO moveComputer(GameActionDTO playerGameActionDTO) throws NotFoundException, UnavailableItemException;
}
