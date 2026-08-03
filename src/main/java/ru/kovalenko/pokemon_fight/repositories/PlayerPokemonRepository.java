package ru.kovalenko.pokemon_fight.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.kovalenko.pokemon_fight.entities.Player;
import ru.kovalenko.pokemon_fight.entities.PlayerPokemon;
import ru.kovalenko.pokemon_fight.entities.Pokemon;
import ru.kovalenko.pokemon_fight.model.PlayerPokemonDTO;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlayerPokemonRepository extends JpaRepository<PlayerPokemon, UUID> {
    List<PlayerPokemon> findAllByPlayerId(UUID playerId);

    @Query("SELECT pp FROM PlayerPokemon pp " +
            "JOIN FETCH pp.pokemon p " +
            "JOIN FETCH p.defaultSkills " +
            "WHERE pp.id = :playerPokemonId")
    Optional<PlayerPokemon> findByIdWithDefaultSkills(@Param("playerPokemonId") UUID playerPokemonId);

    Optional<PlayerPokemon> findByNameAndPlayerAndPokemonAndStoryFlg(String name, Player player, Pokemon pokemon, Boolean storyFlg);
}
