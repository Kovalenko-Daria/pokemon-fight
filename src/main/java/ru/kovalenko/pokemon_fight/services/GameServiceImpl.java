package ru.kovalenko.pokemon_fight.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.kovalenko.pokemon_fight.entities.Game;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.mappers.GameMapper;
import ru.kovalenko.pokemon_fight.model.GameDTO;
import ru.kovalenko.pokemon_fight.model.GameStatus;
import ru.kovalenko.pokemon_fight.model.StartGameDTO;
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
    public GameStatus getGameStatus(UUID gameId) {
        Game game = gameRepository.findById(gameId).orElseThrow(NotFoundException::new);
        return game.getStatus();
    }
}
