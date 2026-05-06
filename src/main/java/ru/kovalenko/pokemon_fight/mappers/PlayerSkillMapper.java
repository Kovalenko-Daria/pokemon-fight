package ru.kovalenko.pokemon_fight.mappers;

import ru.kovalenko.pokemon_fight.entities.PlayerSkill;
import ru.kovalenko.pokemon_fight.model.PlayerSkillDTO;

public interface PlayerSkillMapper {

    PlayerSkillDTO playerSkillToPlayerSkillDTO(PlayerSkill playerSkill);
}
