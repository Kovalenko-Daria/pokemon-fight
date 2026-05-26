package ru.kovalenko.pokemon_fight.mappers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.Game;
import ru.kovalenko.pokemon_fight.entities.StoryProgress;
import ru.kovalenko.pokemon_fight.model.GameDTO;
import ru.kovalenko.pokemon_fight.model.StoryProgressDTO;

@Component
@RequiredArgsConstructor
public class StoryProgressMapper {

    public StoryProgressDTO storyProgressToStoryProgressDTO(StoryProgress storyProgress) {
        if (storyProgress == null) {
            return null;
        }
        return StoryProgressDTO.builder()
                .id(storyProgress.getId())
                .storyName(storyProgress.getStory().getStoryName())
                .status(storyProgress.getStatus())
                .build();
    }
}
