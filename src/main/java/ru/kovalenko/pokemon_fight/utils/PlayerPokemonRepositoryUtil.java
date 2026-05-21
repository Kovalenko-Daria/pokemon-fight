package ru.kovalenko.pokemon_fight.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.PlayerPokemon;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.repositories.PlayerPokemonRepository;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PlayerPokemonRepositoryUtil {
    private final PlayerPokemonRepository playerPokemonRepository;

    public PlayerPokemon getPlayerPokemonByPlayerPokemonId(UUID playerPokemonId) throws NotFoundException {
        return playerPokemonRepository.findByIdWithDefaultSkills(playerPokemonId)
                .orElseThrow(NotFoundException::new);
    }
}
