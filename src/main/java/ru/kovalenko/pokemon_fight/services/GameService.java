package ru.kovalenko.pokemon_fight.services;

import ru.kovalenko.pokemon_fight.model.GameDTO;
import ru.kovalenko.pokemon_fight.model.GameStatus;
import ru.kovalenko.pokemon_fight.model.StartGameDTO;

import java.util.UUID;

public interface GameService {
    GameDTO startGame(StartGameDTO startGameDTO);

    GameStatus getGameStatus(UUID gameId);
}
