package ru.kovalenko.pokemon_fight.mappers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.Story;
import ru.kovalenko.pokemon_fight.entities.StoryAction;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.model.StoryDTO;
import ru.kovalenko.pokemon_fight.model.StoryLevelActionDTO;
import ru.kovalenko.pokemon_fight.utils.*;

@Component
@RequiredArgsConstructor
public class StoryActionMapper {

    private final StoryLevelProgressRepositoryUtil storyLevelProgressRepositoryUtil;
    private final PlayerPokemonRepositoryUtil playerPokemonRepositoryUtil;
    private final SkillRepositoryUtil skillRepositoryUtil;

    public StoryAction storyLevelActionDTOToStoryAction(StoryLevelActionDTO storyLevelActionDTO) throws NotFoundException {
        if (storyLevelActionDTO == null) {
            return null;
        }
        return StoryAction.builder()
                .storyLevelProgress(storyLevelProgressRepositoryUtil.getStoryLevelProgressByStoryLevelProgressId(storyLevelActionDTO.getStoryLevelProgressId()))
                .attackPlayerPokemon(playerPokemonRepositoryUtil.getPlayerPokemonByPlayerPokemonId(storyLevelActionDTO.getAttackPlayerPokemonId()))
                .defensePlayerPokemon(playerPokemonRepositoryUtil.getPlayerPokemonByPlayerPokemonId(storyLevelActionDTO.getDefensePlayerPokemonId()))
                .attackSkill(skillRepositoryUtil.getSkillBySkillId(storyLevelActionDTO.getAttackSkillId()))
                .build();
    }
}
