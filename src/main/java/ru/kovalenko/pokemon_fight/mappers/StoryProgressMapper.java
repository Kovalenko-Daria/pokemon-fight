package ru.kovalenko.pokemon_fight.mappers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.Game;
import ru.kovalenko.pokemon_fight.entities.StoryProgress;
import ru.kovalenko.pokemon_fight.model.GameDTO;
import ru.kovalenko.pokemon_fight.model.StoryLevelDTO;
import ru.kovalenko.pokemon_fight.model.StoryProgressDTO;
import ru.kovalenko.pokemon_fight.utils.StoryLevelUtil;

@Component
@RequiredArgsConstructor
public class StoryProgressMapper {

    private final StoryLevelUtil storyLevelUtil;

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

    public StoryLevelDTO storyProgressToStoryLevelDTO(StoryProgress storyProgress) {
        if (storyProgress.getNextStoryLevel() == null) {
            return null;
        }
        return StoryLevelDTO.builder()
                .viewStoryLevelName(storyLevelUtil.getViewStoryLevelName(storyProgress.getNextStoryLevel().getStoryLevelName()))
                .storyLevelCoin(storyLevelUtil.getStoryLevelCoin(storyProgress.getNextStoryLevel().getStoryLevelName()))
                .storyLevelScore(storyLevelUtil.getStoryLevelScore(storyProgress.getNextStoryLevel().getStoryLevelName()))
                .storyLevelLocation(storyLevelUtil.getStoryLevelLocation(storyProgress.getNextStoryLevel().getStoryLevelName()))
                .storyLevelCharacters(storyLevelUtil.getStoryLevelCharacters(storyProgress.getNextStoryLevel().getStoryLevelName()))
                .build();
    }
}
