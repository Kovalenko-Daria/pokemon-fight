package ru.kovalenko.pokemon_fight.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.kovalenko.pokemon_fight.entities.Game;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.mappers.GameMapper;
import ru.kovalenko.pokemon_fight.model.*;
import ru.kovalenko.pokemon_fight.repositories.GameRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GameServiceImpl implements GameService {

    private final GameRepository gameRepository;
    private final GameMapper gameMapper;

    @Override
    public GameDTO startGame(StartGameDTO startGameDTO) {
        Game newGame = Game.builder()
                .type(startGameDTO.getGameType())
                .status(GameStatus.NEW)
                .build();
        return gameMapper.gameToGameDTO(gameRepository.save(newGame));
    }

    @Override
    public GameDataDTO getGameData(UUID gameId) {
        return null;
    }

    @Override
    public GameDataDTO moveComputer(UUID gameId) {
        return null;
    }

    @Override
    public GameDataDTO movePlayer(GameActionDTO playerGameActionDTO) {
        return null;
    }
}
