package ru.kovalenko.pokemon_fight.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kovalenko.pokemon_fight.entities.Story;
import ru.kovalenko.pokemon_fight.entities.StoryProgress;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StoryRepository extends JpaRepository<Story, UUID> {
    List<Story> findAllByAvailability(Boolean availability);

    Optional<Story> findByIdAndAvailability(UUID storyId, Boolean availability);

    Optional<Story> findFirstByStoryNameAndVersion(String storyName, Integer version);
}
