package ru.kovalenko.pokemon_fight.mappers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.Game;
import ru.kovalenko.pokemon_fight.model.GameDTO;

@Component
@RequiredArgsConstructor
public class GameMapper {

    private final PlayerMapper playerMapper;
    private final GamePokemonMapper gamePokemonMapper;

    public GameDTO gameToGameDTO(Game game) {
        if (game == null) {
            return null;
        }
        return GameDTO.builder()
                .id(game.getId())
                .type(game.getType())
                .status(game.getStatus())
                .size(game.getSize())
                .winnerPlayerDTO((game.getWinnerPlayer() != null)? playerMapper.playerToPlayerDTO(game.getWinnerPlayer()): null)
                .gamePokemonDTOList(game.getGamePokemonList()
                        .stream()
                        .map(gamePokemonMapper::gamePokemonToGamePokemonDTO)
                        .toList())
                .build();
    }
}
