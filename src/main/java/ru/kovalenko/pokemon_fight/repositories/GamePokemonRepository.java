package ru.kovalenko.pokemon_fight.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.kovalenko.pokemon_fight.entities.Game;
import ru.kovalenko.pokemon_fight.entities.GamePokemon;
import ru.kovalenko.pokemon_fight.model.GameStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GamePokemonRepository extends JpaRepository<GamePokemon, UUID> {
    List<GamePokemon> findAllByGameId(UUID gameId);
    GamePokemon findByGameIdAndPlayerPokemonPlayerId(UUID gameId, UUID playerId);
    GamePokemon findByGameIdAndPlayerPokemonPlayerIdNot(UUID gameId, UUID playerId);

    List<GamePokemon> findAllByGameStatusInAndPlayerPokemonPlayerId(List<GameStatus> status, UUID playerId);

    @Query("""
    SELECT gp FROM GamePokemon gp
    JOIN FETCH gp.playerPokemon pp
    JOIN FETCH pp.pokemon p
    LEFT JOIN FETCH p.defaultSkills
    WHERE gp.id = :gamePokemonId
    """)
    Optional<GamePokemon> findByIdWithSkills(@Param("gamePokemonId") UUID gamePokemonId);

    @Query("""
    SELECT gp FROM GamePokemon gp
    JOIN FETCH gp.playerPokemon pp
    JOIN FETCH pp.pokemon p
    LEFT JOIN FETCH p.defaultSkills
    WHERE gp.game.id = :gameId
    """)
    List<GamePokemon> findAllByGameIdWithSkills(@Param("gameId") UUID gameId);
}
