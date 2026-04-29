package ru.kovalenko.pokemon_fight.services;

import ru.kovalenko.pokemon_fight.model.*;

import java.util.UUID;

public interface GameService {
    GameDTO startGame(StartGameDTO startGameDTO);

    GameDataDTO getGameData(UUID gameId);

    GameDataDTO moveComputer(UUID gameId);

    GameDataDTO movePlayer(GameActionDTO playerGameActionDTO);
}
