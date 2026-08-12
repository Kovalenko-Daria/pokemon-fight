package ru.kovalenko.pokemon_fight.mappers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.Game;
import ru.kovalenko.pokemon_fight.entities.StoryLevelProgress;
import ru.kovalenko.pokemon_fight.entities.StoryProgress;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.model.GameDTO;
import ru.kovalenko.pokemon_fight.model.StoryLevelDTO;
import ru.kovalenko.pokemon_fight.model.StoryProgressDTO;
import ru.kovalenko.pokemon_fight.utils.StoryLevelProgressRepositoryUtil;
import ru.kovalenko.pokemon_fight.utils.StoryLevelUtil;
import ru.kovalenko.pokemon_fight.utils.StoryProgressRepositoryUtil;
import ru.kovalenko.pokemon_fight.utils.StoryUtil;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class StoryProgressMapper {

    private final StoryLevelUtil storyLevelUtil;
    private final StoryUtil storyUtil;
    private final StoryLevelProgressRepositoryUtil storyLevelProgressRepositoryUtil;
    private final StoryLevelProgressMapper storyLevelProgressMapper;

    public StoryProgressDTO storyProgressToStoryProgressDTO(StoryProgress storyProgress) {
        if (storyProgress == null) {
            return null;
        }
        return StoryProgressDTO.builder()
                .id(storyProgress.getId())
                .viewStoryName(storyUtil.getViewStoryName(storyProgress.getStory().getStoryName(), storyProgress.getStory().getVersion()))
                .status(storyProgress.getStatus())
                .storyLevelProgress(storyLevelProgressMapper.storyLevelProgressToStoryLevelProgressDTO(
                        storyLevelProgressRepositoryUtil.getStoryLevelProgressByStoryProgressId(storyProgress.getId())
                        .orElse(null)))
                .build();
    }

    public StoryLevelDTO storyProgressToStoryLevelDTO(StoryProgress storyProgress) {
        if (storyProgress.getNextStoryLevel() == null) {
            return null;
        }
        Optional<StoryLevelProgress> nextStoryLevelProgress = storyLevelProgressRepositoryUtil.getStoryLevelProgressByStoryProgressId(storyProgress.getId());
        return StoryLevelDTO.builder()
                .viewStoryLevelName(storyLevelUtil.getViewStoryLevelName(storyProgress.getNextStoryLevel().getStoryLevelName()))
                .storyLevelCoin(storyLevelUtil.getStoryLevelCoin(storyProgress.getNextStoryLevel().getStoryLevelName()))
                .storyLevelScore(storyLevelUtil.getStoryLevelScore(storyProgress.getNextStoryLevel().getStoryLevelName()))
                .storyLevelLocation(storyLevelUtil.getStoryLevelLocation(storyProgress.getNextStoryLevel().getStoryLevelName()))
                .storyLevelCharacters(storyLevelUtil.getStoryLevelCharacters(storyProgress.getNextStoryLevel().getStoryLevelName()))
                .storyLevelProgressId(nextStoryLevelProgress.map(StoryLevelProgress::getId).orElse(null))
                .build();
    }
}
