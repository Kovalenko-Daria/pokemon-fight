package ru.kovalenko.pokemon_fight.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.Pokemon;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.repositories.PokemonRepository;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PokemonRepositoryUtil {
    private final PokemonRepository pokemonRepository;

    public Pokemon getPokemonByPokemonId(UUID pokemonId) throws NotFoundException {
        return pokemonRepository.findById(pokemonId)
                .orElseThrow(NotFoundException::new);
    }
}
