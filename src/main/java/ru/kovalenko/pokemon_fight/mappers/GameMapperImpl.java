package ru.kovalenko.pokemon_fight.mappers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.Game;
import ru.kovalenko.pokemon_fight.model.GameDTO;
import ru.kovalenko.pokemon_fight.model.GameStatus;
import ru.kovalenko.pokemon_fight.model.GameType;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GameMapperImpl implements GameMapper {

    private final PlayerMapper playerMapper;

    @Override
    public Game gameDTOToGame(GameDTO gameDTO) {
        if (gameDTO == null) {
            return null;
        }
        Game game = new Game();
        game.setId(gameDTO.getId());
        game.setType(gameDTO.getType());
        game.setStatus(gameDTO.getStatus());
        return game;
    }

    @Override
    public GameDTO gameToGameDTO(Game game) {
        if (game == null) {
            return null;
        }
        GameDTO gameDTO = new GameDTO();
        gameDTO.setId(game.getId());
        gameDTO.setType(game.getType());
        gameDTO.setStatus(game.getStatus());
        if (game.getWinnerPlayer() != null) {
            gameDTO.setWinnerPlayerDTO(playerMapper.playerToPlayerDTO(game.getWinnerPlayer()));
        }
        return gameDTO;
    }
}
