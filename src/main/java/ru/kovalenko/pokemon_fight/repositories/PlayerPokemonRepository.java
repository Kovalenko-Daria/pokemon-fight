package ru.kovalenko.pokemon_fight.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kovalenko.pokemon_fight.entities.PlayerPokemon;
import ru.kovalenko.pokemon_fight.model.PlayerPokemonDTO;

import java.util.List;
import java.util.UUID;

public interface PlayerPokemonRepository extends JpaRepository<PlayerPokemon, UUID> {
    List<PlayerPokemon> findAllByPlayerId(UUID playerId);
}
