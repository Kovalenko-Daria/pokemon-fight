package ru.kovalenko.pokemon_fight.mappers;

import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.Skill;
import ru.kovalenko.pokemon_fight.model.SkillDTO;

import java.util.HashSet;

@Component
public class SkillMapperImpl implements SkillMapper {

    @Override
    public SkillDTO skillToSkillDTO(Skill skill) {
        if (skill == null) {
            return null;
        }
        return SkillDTO.builder()
                .id(skill.getId())
                .name(skill.getName())
                .heal(skill.getHeal())
                .harm(skill.getHarm())
                .price(skill.getPrice())
                .imageName(skill.getImageName())
                .build();
    }
}
