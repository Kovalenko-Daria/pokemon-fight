package ru.kovalenko.pokemon_fight.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.StoryLevelProgress;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.mappers.SkillMapper;
import ru.kovalenko.pokemon_fight.model.StoryLevelActionDTO;
import ru.kovalenko.pokemon_fight.model.StoryLevelActionWSDTO;
import ru.kovalenko.pokemon_fight.repositories.StoryLevelProgressRepository;

@Component
@RequiredArgsConstructor
public class StoryActionUtil {

    private final StoryLevelProgressRepository storyLevelProgressRepository;
    private final PlayerPokemonRepositoryUtil playerPokemonRepositoryUtil;

    private final SkillRepositoryUtil skillRepositoryUtil;
    private final SkillMapper skillMapper;

    public StoryLevelActionWSDTO storyLevelActionDTOToWSDTO(StoryLevelActionDTO storyLevelActionDTO) throws NotFoundException {
        return StoryLevelActionWSDTO.builder()
                .attackPlayerPokemonId(storyLevelActionDTO.getAttackPlayerPokemonId())
                .attackSkill(skillMapper.skillToSkillDTO(skillRepositoryUtil.getSkillBySkillId(storyLevelActionDTO.getAttackSkillId())))
                .defensePlayerPokemonId(storyLevelActionDTO.getDefensePlayerPokemonId())
                .build();
    }
}
