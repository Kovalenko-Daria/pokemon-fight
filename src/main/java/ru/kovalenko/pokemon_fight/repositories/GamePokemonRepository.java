package ru.kovalenko.pokemon_fight.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kovalenko.pokemon_fight.entities.Game;
import ru.kovalenko.pokemon_fight.entities.GamePokemon;
import ru.kovalenko.pokemon_fight.model.GameStatus;

import java.util.List;
import java.util.UUID;

public interface GamePokemonRepository extends JpaRepository<GamePokemon, UUID> {
    List<GamePokemon> findAllByGameId(UUID gameId);
    GamePokemon findByGameIdAndPlayerPokemonPlayerId(UUID gameId, UUID playerId);
    GamePokemon findByGameIdAndPlayerPokemonPlayerIdNot(UUID gameId, UUID playerId);

    List<GamePokemon> findAllByGameStatusInAndPlayerPokemonPlayerId(List<GameStatus> status, UUID playerId);
}
