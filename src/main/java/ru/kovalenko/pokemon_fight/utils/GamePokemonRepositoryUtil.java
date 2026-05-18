package ru.kovalenko.pokemon_fight.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.GamePokemon;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.repositories.GamePokemonRepository;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GamePokemonRepositoryUtil {
    private final GamePokemonRepository gamePokemonRepository;

    public GamePokemon getGamePokemonByGamePokemonId(UUID gamePokemonId) throws NotFoundException {
        return gamePokemonRepository.findByIdWithSkills(gamePokemonId)
                .orElseThrow(NotFoundException::new);
    }
}
