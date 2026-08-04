package ru.kovalenko.pokemon_fight.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.StoryLevelProgress;
import ru.kovalenko.pokemon_fight.entities.StoryProgress;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.repositories.StoryLevelProgressRepository;

import java.util.List;
import java.util.UUID;

import static ru.kovalenko.pokemon_fight.services.StoryService.ACTIVE_STORY_LEVEL_PROGRESS_STATUS;

@Component
@RequiredArgsConstructor
public class StoryLevelProgressRepositoryUtil {
    private final StoryLevelProgressRepository storyLevelProgressRepository;

    public StoryLevelProgress getStoryLevelProgressByStoryProgress(StoryProgress storyProgress) throws NotFoundException {
        List<StoryLevelProgress> storyLevelProgresses = storyLevelProgressRepository.findAllByStoryProgress(storyProgress);
        if (storyLevelProgresses.size() == 0) {
            throw new NotFoundException();
        }
        return storyLevelProgresses.stream()
                .filter(storyLevelProgress -> ACTIVE_STORY_LEVEL_PROGRESS_STATUS.contains(storyLevelProgress.getStatus()))
                .findFirst()
                .orElseThrow();
    }

    public StoryLevelProgress getStoryLevelProgressByStoryLevelProgressId(UUID storyLevelProgressId) throws NotFoundException {
        return storyLevelProgressRepository.findById(storyLevelProgressId)
                .orElseThrow();
    }
}
