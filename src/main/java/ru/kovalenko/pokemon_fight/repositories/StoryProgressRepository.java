package ru.kovalenko.pokemon_fight.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kovalenko.pokemon_fight.entities.StoryProgress;

import java.util.List;
import java.util.UUID;

public interface StoryProgressRepository extends JpaRepository<StoryProgress, UUID> {
    List<StoryProgress> findAllByPlayerId(UUID playerId);
}
