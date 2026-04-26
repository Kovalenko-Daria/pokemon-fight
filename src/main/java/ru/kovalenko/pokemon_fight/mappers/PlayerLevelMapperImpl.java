package ru.kovalenko.pokemon_fight.mappers;

import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.PlayerLevel;
import ru.kovalenko.pokemon_fight.model.PlayerLevelDTO;

@Component
public class PlayerLevelMapperImpl implements PlayerLevelMapper {

    @Override
    public PlayerLevel playerLevelDTOToPlayerLevel(PlayerLevelDTO playerLevelDTO) {
        if (playerLevelDTO == null) {
            return null;
        }
        PlayerLevel playerLevel = new PlayerLevel();
        playerLevel.setId(playerLevelDTO.getId());
        playerLevel.setNumber(playerLevelDTO.getNumber());
        playerLevel.setStartScore(playerLevelDTO.getStartScore());
        return playerLevel;
    }

    @Override
    public PlayerLevelDTO playerLevelToPlayerLevelDTO(PlayerLevel playerLevel) {
        if (playerLevel == null) {
            return null;
        }
        PlayerLevelDTO playerLevelDTO = new PlayerLevelDTO();
        playerLevelDTO.setId(playerLevel.getId());
        playerLevelDTO.setNumber(playerLevel.getNumber());
        playerLevelDTO.setStartScore(playerLevel.getStartScore());
        return playerLevelDTO;
    }
}
