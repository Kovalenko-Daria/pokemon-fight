package ru.kovalenko.pokemon_fight.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.Player;
import ru.kovalenko.pokemon_fight.entities.Story;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.repositories.PlayerRepository;
import ru.kovalenko.pokemon_fight.repositories.StoryRepository;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class StoryRepositoryUtil {
    private final StoryRepository storyRepository;

    public Story getStoryByStoryIdAndAvailability(UUID storyId, Boolean availability) throws NotFoundException {
        return storyRepository.findByIdAndAvailability(storyId, availability)
                .orElseThrow(NotFoundException::new);
    }
}
