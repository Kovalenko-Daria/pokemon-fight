package ru.kovalenko.pokemon_fight.mappers;

import ru.kovalenko.pokemon_fight.entities.PlayerSkill;
import ru.kovalenko.pokemon_fight.model.PlayerSkillDTO;

public interface PlayerSkillMapper {

    PlayerSkill playerSkillDTOToPlayerSkill(PlayerSkillDTO playerSkillDTO);

    PlayerSkillDTO playerSkillToPlayerSkillDTO(PlayerSkill playerSkill);
}
