package ru.kovalenko.pokemon_fight.mappers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.PlayerSkill;
import ru.kovalenko.pokemon_fight.model.PlayerSkillDTO;

@RequiredArgsConstructor
@Component
public class PlayerSkillMapperImpl implements PlayerSkillMapper {

    private final SkillMapper skillMapper;

    @Override
    public PlayerSkill playerSkillDTOToPlayerSkill(PlayerSkillDTO playerSkillDTO) {
        if (playerSkillDTO == null) {
            return null;
        }
        PlayerSkill playerSkill = new PlayerSkill();
        playerSkill.setId(playerSkillDTO.getId());
        playerSkill.setStatus(playerSkillDTO.getStatus());
        return playerSkill;
    }

    @Override
    public PlayerSkillDTO playerSkillToPlayerSkillDTO(PlayerSkill playerSkill) {
        if (playerSkill == null) {
            return null;
        }
        PlayerSkillDTO playerSkillDTO = new PlayerSkillDTO();
        playerSkillDTO.setId(playerSkill.getId());
        playerSkillDTO.setSkill(skillMapper.skillToSkillDTO(playerSkill.getSkill()));
        playerSkillDTO.setStatus(playerSkill.getStatus());
        playerSkillDTO.setBuyTransactionId(playerSkill.getBuyTransaction().getId());
        if (playerSkill.getReturnTransaction() != null) {
            playerSkillDTO.setReturnTransactionId(playerSkill.getReturnTransaction().getId());
        }
        return playerSkillDTO;
    }
}
