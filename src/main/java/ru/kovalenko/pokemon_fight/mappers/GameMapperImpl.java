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
    public GameDTO gameToGameDTO(Game game) {
        if (game == null) {
            return null;
        }
        return GameDTO.builder()
                .id(game.getId())
                .type(game.getType())
                .status(game.getStatus())
                .winnerPlayerDTO((game.getWinnerPlayer() != null)? playerMapper.playerToPlayerDTO(game.getWinnerPlayer()): null)
                .build();
    }
}
