package ru.kovalenko.pokemon_fight.mappers;

import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.Skill;
import ru.kovalenko.pokemon_fight.model.SkillDTO;

@Component
public class SkillMapper {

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
                .cooldown(skill.getCooldown())
                .build();
    }
}
