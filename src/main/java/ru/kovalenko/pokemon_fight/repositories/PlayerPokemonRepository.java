package ru.kovalenko.pokemon_fight.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kovalenko.pokemon_fight.entities.PlayerPokemon;

import java.util.UUID;

public interface PlayerPokemonRepository extends JpaRepository<PlayerPokemon, UUID> {
}
