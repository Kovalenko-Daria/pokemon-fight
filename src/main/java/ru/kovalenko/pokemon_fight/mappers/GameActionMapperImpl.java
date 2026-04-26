package ru.kovalenko.pokemon_fight.mappers;

import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.GameAction;
import ru.kovalenko.pokemon_fight.model.GameActionDTO;

@Component
public class GameActionMapperImpl implements GameActionMapper {

    @Override
    public GameAction gameActionDTOToGameAction(GameActionDTO gameActionDTO) {
        if (gameActionDTO == null) {
            return null;
        }
        GameAction gameAction = new GameAction();
        gameAction.setId(gameActionDTO.getId());
        return gameAction;
    }

    @Override
    public GameActionDTO gameActionToGameActionDTO(GameAction gameAction) {
        if (gameAction == null) {
            return null;
        }
        GameActionDTO gameActionDTO = new GameActionDTO();
        gameActionDTO.setId(gameAction.getId());
        return gameActionDTO;
    }
}
