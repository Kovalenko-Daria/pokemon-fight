package ru.kovalenko.pokemon_fight.mappers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.StoryLevelProgress;
import ru.kovalenko.pokemon_fight.entities.StoryProgress;
import ru.kovalenko.pokemon_fight.model.StoryLevelProgressDTO;
import ru.kovalenko.pokemon_fight.model.StoryProgressDTO;

@Component
@RequiredArgsConstructor
public class StoryLevelProgressMapper {

    public StoryLevelProgressDTO storyLevelProgressToStoryLevelProgressDTO(StoryLevelProgress storyLevelProgress) {
        if (storyLevelProgress == null) {
            return null;
        }
        return StoryLevelProgressDTO.builder()
                .storyLevelProgressId(storyLevelProgress.getId())
                .levelName(storyLevelProgress.getStoryLevel().getStoryLevelName())
                .levelVersion(storyLevelProgress.getStoryLevel().getVersion())
                .status(storyLevelProgress.getStatus())
                .storyLevelPokemonList(storyLevelProgress.getStoryLevelPokemonList())
                .build();
    }
}
