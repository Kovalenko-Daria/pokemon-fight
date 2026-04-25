package ru.kovalenko.pokemon_fight.mappers;

import ru.kovalenko.pokemon_fight.entities.PlayerLevel;
import ru.kovalenko.pokemon_fight.model.PlayerLevelDTO;

public interface PlayerLevelMapper {

    PlayerLevel playerLevelDTOToPlayerLevel(PlayerLevelDTO playerLevelDTO);
    PlayerLevelDTO playerLevelToPlayerLevelDTO(PlayerLevel playerLevel);
}
