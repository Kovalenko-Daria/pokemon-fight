package ru.kovalenko.pokemon_fight.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.StoryLevel;
import ru.kovalenko.pokemon_fight.entities.StoryProgress;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.repositories.StoryProgressRepository;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class StoryProgressRepositoryUtil {
    private final StoryProgressRepository storyProgressRepository;
    private final StoryLevelRepositoryUtil storyLevelRepositoryUtil;

    public StoryProgress getStoryProgressByStoryProgressId(UUID storyProgressId) throws NotFoundException {
        return storyProgressRepository.findById(storyProgressId)
                .orElseThrow(NotFoundException::new);
    }

    public StoryLevel getNextStoryLevel(UUID storyProgressId) throws NotFoundException {
        StoryProgress storyProgress = storyProgressRepository.findById(storyProgressId)
                .orElseThrow(NotFoundException::new);
        Boolean foundCurrentLevelFlg = false;
        StoryLevel nextStoryLevel = null;
        for (UUID storyLevelId : storyProgress.getStory().getStoryLevelList()) {
            if (foundCurrentLevelFlg) {
                nextStoryLevel = storyLevelRepositoryUtil.getStoryLevelByStoryLevelId(storyLevelId);
                break;
            }
            if (storyLevelRepositoryUtil.getStoryLevelByStoryLevelId(storyLevelId).getId().equals(storyProgress.getNextStoryLevel().getId())) {
                foundCurrentLevelFlg = true;
            }
        }
        return nextStoryLevel;
    }
}
