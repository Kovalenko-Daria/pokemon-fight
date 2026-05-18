package ru.kovalenko.pokemon_fight.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.PlayerSkill;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.repositories.PlayerSkillRepository;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PlayerSkillRepositoryUtil {
    private final PlayerSkillRepository playerSkillRepository;

    public PlayerSkill getPlayerSkillByPlayerSkillId(UUID playerSkillId) throws NotFoundException {
        return playerSkillRepository.findById(playerSkillId)
                .orElseThrow(NotFoundException::new);
    }
}
