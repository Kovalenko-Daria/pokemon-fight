package ru.kovalenko.pokemon_fight.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kovalenko.pokemon_fight.entities.GameAction;

import java.util.UUID;

public interface GameActionRepository extends JpaRepository<GameAction, UUID> {
    GameAction findFirstByGameIdAndAttackPlayerPokemonIdOrderByTimeDesc(UUID gameId, UUID attackPlayerPokemonId);
}
