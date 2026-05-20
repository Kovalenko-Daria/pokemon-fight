package ru.kovalenko.pokemon_fight.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kovalenko.pokemon_fight.entities.GamePlayer;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GamePlayerRepository extends JpaRepository<GamePlayer, UUID> {
    Optional<GamePlayer> findGamePlayerByGameIdAndPlayerId(UUID gameId, UUID playerId);

    List<GamePlayer> findAllByPlayerId(UUID playerId);

    List<GamePlayer> findAllByGameId(UUID gameId);
}
