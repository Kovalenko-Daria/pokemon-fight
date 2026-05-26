package ru.kovalenko.pokemon_fight.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.StoryLevel;
import ru.kovalenko.pokemon_fight.entities.StoryLevelProgress;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.repositories.StoryLevelProgressRepository;
import ru.kovalenko.pokemon_fight.repositories.StoryLevelRepository;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class StoryLevelRepositoryUtil {
    private final StoryLevelRepository storyLevelRepository;

    public StoryLevel getStoryLevelByStoryLevelId(UUID storyLevelId) throws NotFoundException {
        return storyLevelRepository.findById(storyLevelId)
                .orElseThrow(NotFoundException::new);
    }
}
