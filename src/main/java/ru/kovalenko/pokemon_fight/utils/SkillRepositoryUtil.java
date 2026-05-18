package ru.kovalenko.pokemon_fight.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.Skill;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.repositories.SkillRepository;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SkillRepositoryUtil {
    private final SkillRepository skillRepository;

    public Skill getSkillBySkillId(UUID skillId) throws NotFoundException {
        return skillRepository.findById(skillId)
                .orElseThrow(NotFoundException::new);
    }
}
