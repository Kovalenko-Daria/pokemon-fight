package ru.kovalenko.pokemon_fight.mappers;

import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.Skill;
import ru.kovalenko.pokemon_fight.model.SkillDTO;

import java.util.HashSet;

@Component
public class SkillMapperImpl implements SkillMapper {

    @Override
    public Skill skillDTOToSkill(SkillDTO skillDTO) {
        if (skillDTO == null) {
            return null;
        }
        Skill skill = new Skill();
        skill.setId(skillDTO.getId());
        skill.setName(skillDTO.getName());
        skill.setHeal(skillDTO.getHeal());
        skill.setHarm(skillDTO.getHarm());
        skill.setPrice(skillDTO.getPrice());
        skill.setPokemons(new HashSet<>());
        skill.setImageName(skillDTO.getImageName());
        return skill;
    }

    @Override
    public SkillDTO skillToSkillDTO(Skill skill) {
        if (skill == null) {
            return null;
        }
        SkillDTO skillDTO = new SkillDTO();
        skillDTO.setId(skill.getId());
        skillDTO.setName(skill.getName());
        skillDTO.setHeal(skill.getHeal());
        skillDTO.setHarm(skill.getHarm());
        skillDTO.setPrice(skill.getPrice());
        skillDTO.setImageName(skill.getImageName());
        return skillDTO;
    }
}
