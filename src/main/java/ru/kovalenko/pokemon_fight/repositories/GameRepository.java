package ru.kovalenko.pokemon_fight.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kovalenko.pokemon_fight.entities.Game;

import java.util.UUID;

public interface GameRepository extends JpaRepository<Game, UUID> {
}
