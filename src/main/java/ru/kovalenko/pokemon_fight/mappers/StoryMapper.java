package ru.kovalenko.pokemon_fight.mappers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.Story;
import ru.kovalenko.pokemon_fight.entities.StoryProgress;
import ru.kovalenko.pokemon_fight.model.StoryDTO;
import ru.kovalenko.pokemon_fight.model.StoryProgressDTO;

@Component
@RequiredArgsConstructor
public class StoryMapper {

    public StoryDTO storyToStoryDTO(Story story) {
        if (story == null) {
            return null;
        }
        return StoryDTO.builder()
                .id(story.getId())
                .storyName(story.getStoryName())
                .version(story.getVersion())
                .build();
    }
}
