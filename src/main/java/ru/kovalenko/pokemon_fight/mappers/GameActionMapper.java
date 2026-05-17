package ru.kovalenko.pokemon_fight.mappers;

import ru.kovalenko.pokemon_fight.entities.GameAction;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.model.GameActionDTO;
import ru.kovalenko.pokemon_fight.model.GameActionWSDTO;

public interface GameActionMapper {

    GameAction gameActionDTOToGameAction(GameActionDTO gameActionDTO) throws NotFoundException;

    GameActionWSDTO gameActionDTOToWSDTO(GameActionDTO gameActionDTO) throws NotFoundException;
}
