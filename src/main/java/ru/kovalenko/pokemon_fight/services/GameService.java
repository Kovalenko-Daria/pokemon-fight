package ru.kovalenko.pokemon_fight.services;

import ru.kovalenko.pokemon_fight.entities.Game;
import ru.kovalenko.pokemon_fight.model.*;

import java.util.UUID;

public interface GameService {
    public static final Integer GAME_POKEMON_HP = 1000;
    public static final GameStatus NEW_GAME_STATUS=GameStatus.NEW;

    GameDTO startGame(StartGameDTO startGameDTO);

    GameDataWSDTO getGameData(UUID gameId);

    GameActionDTO createMoveComputer(UUID gameId);

    GameDataWSDTO movePlayer(GameActionDTO playerGameActionDTO);

    GameDataWSDTO moveComputer(GameActionDTO playerGameActionDTO);
}
