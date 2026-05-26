package ru.kovalenko.pokemon_fight.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kovalenko.pokemon_fight.entities.StoryLevel;
import ru.kovalenko.pokemon_fight.entities.StoryLevelProgress;

import java.util.UUID;

public interface StoryLevelRepository extends JpaRepository<StoryLevel, UUID> {
}
