package ru.kovalenko.pokemon_fight.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kovalenko.pokemon_fight.entities.StoryAction;

import java.util.UUID;

public interface StoryActionRepository extends JpaRepository<StoryAction, UUID> {

    StoryAction findFirstByStoryLevelProgressIdAndAttackPlayerPokemonIdOrderByTimeDesc(UUID storyLevelProgressId, UUID attackPlayerPokemonId);
}
