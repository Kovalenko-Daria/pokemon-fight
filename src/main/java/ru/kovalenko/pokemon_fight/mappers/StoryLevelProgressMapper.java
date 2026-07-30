package ru.kovalenko.pokemon_fight.mappers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.StoryLevelProgress;
import ru.kovalenko.pokemon_fight.model.StoryLevelProgressDTO;

@Component
@RequiredArgsConstructor
public class StoryLevelProgressMapper {

    public StoryLevelProgressDTO storyLevelProgressToStoryLevelProgressDTO(StoryLevelProgress storyLevelProgress) {
        if (storyLevelProgress == null) {
            return null;
        }
        return StoryLevelProgressDTO.builder()
                .storyProgressId(storyLevelProgress.getStoryProgress().getId())
                .storyLevelProgressId(storyLevelProgress.getId())
                .levelName(storyLevelProgress.getStoryLevel().getStoryLevelName())
                .status(storyLevelProgress.getStatus())
                .storyLevelPokemonList(storyLevelProgress.getStoryLevelPokemonList())
                .build();
    }
}
