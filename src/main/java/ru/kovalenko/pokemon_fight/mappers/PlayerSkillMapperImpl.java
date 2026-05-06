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
    public PlayerSkillDTO playerSkillToPlayerSkillDTO(PlayerSkill playerSkill) {
        if (playerSkill == null) {
            return null;
        }
        return PlayerSkillDTO.builder()
                .id(playerSkill.getId())
                .skill(skillMapper.skillToSkillDTO(playerSkill.getSkill()))
                .status(playerSkill.getStatus())
                .buyTransactionId(playerSkill.getBuyTransaction().getId())
                .returnTransactionId((playerSkill.getReturnTransaction() != null)?
                        playerSkill.getReturnTransaction().getId() : null)
                .build();
    }
}
