package ru.kovalenko.pokemon_fight.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kovalenko.pokemon_fight.entities.GamePokemon;

import java.util.UUID;

public interface GamePokemonRepository extends JpaRepository<GamePokemon, UUID> {
}
