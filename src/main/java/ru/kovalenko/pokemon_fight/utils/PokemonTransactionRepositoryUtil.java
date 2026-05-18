package ru.kovalenko.pokemon_fight.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.PokemonTransaction;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.repositories.PokemonTransactionRepository;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PokemonTransactionRepositoryUtil {
    private final PokemonTransactionRepository pokemonTransactionRepository;

    public PokemonTransaction getPokemonTransactionByPokemonTransactionId(UUID pokemonTransactionId) throws NotFoundException {
        return pokemonTransactionRepository.findById(pokemonTransactionId)
                .orElseThrow(NotFoundException::new);
    }
}
