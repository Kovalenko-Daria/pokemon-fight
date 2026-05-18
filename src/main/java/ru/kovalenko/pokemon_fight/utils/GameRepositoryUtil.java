package ru.kovalenko.pokemon_fight.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.Game;
import ru.kovalenko.pokemon_fight.entities.PlayerPokemon;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.repositories.GameRepository;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GameRepositoryUtil {

    private final GameRepository gameRepository;

    public Game getGameByGameId(UUID gameId) throws NotFoundException {
        return gameRepository.findById(gameId)
                .orElseThrow(NotFoundException::new);
    }
}
