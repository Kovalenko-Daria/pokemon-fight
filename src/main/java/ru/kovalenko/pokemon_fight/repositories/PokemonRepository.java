package ru.kovalenko.pokemon_fight.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kovalenko.pokemon_fight.entities.Pokemon;
import ru.kovalenko.pokemon_fight.model.PokemonType;

import java.util.UUID;

public interface PokemonRepository extends JpaRepository<Pokemon, UUID> {
    Pokemon findByPokemonType(PokemonType pokemonType);
}
