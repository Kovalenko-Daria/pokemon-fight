package ru.kovalenko.pokemon_fight.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kovalenko.pokemon_fight.entities.StoryLevelProgress;
import ru.kovalenko.pokemon_fight.entities.StoryProgress;

import java.util.List;
import java.util.UUID;

public interface StoryLevelProgressRepository extends JpaRepository<StoryLevelProgress, UUID> {
    List<StoryLevelProgress> findAllByStoryProgress(StoryProgress storyProgress);
}
