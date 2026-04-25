package ru.kovalenko.pokemon_fight.mappers;

import ru.kovalenko.pokemon_fight.entities.Skill;
import ru.kovalenko.pokemon_fight.model.SkillDTO;

public interface SkillMapper {

    Skill skillDTOToSkill(SkillDTO skillDTO);

    SkillDTO skillToSkillDTO(Skill skill);
}
