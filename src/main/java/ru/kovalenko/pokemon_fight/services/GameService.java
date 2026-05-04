package ru.kovalenko.pokemon_fight.services;

import ru.kovalenko.pokemon_fight.model.*;

import java.util.UUID;

public interface GameService {
    public static final Integer GAME_POKEMON_HP = 1000;

    GameDTO startGame(StartGameDTO startGameDTO);

    GameDataWSDTO getGameData(UUID gameId);

    GameActionDTO createMoveComputer(UUID gameId);

    GameDataWSDTO movePlayer(GameActionDTO playerGameActionDTO);

    GameDataWSDTO moveComputer(GameActionDTO playerGameActionDTO);
}
