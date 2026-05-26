package ru.kovalenko.pokemon_fight.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.Story;
import ru.kovalenko.pokemon_fight.entities.StoryProgress;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.repositories.StoryProgressRepository;
import ru.kovalenko.pokemon_fight.repositories.StoryRepository;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class StoryProgressRepositoryUtil {
    private final StoryProgressRepository storyProgressRepository;

    public StoryProgress getStoryProgressByStoryProgressId(UUID storyProgressId) throws NotFoundException {
        return storyProgressRepository.findById(storyProgressId)
                .orElseThrow(NotFoundException::new);
    }
}
