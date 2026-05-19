package ru.kovalenko.pokemon_fight.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.GamePlayer;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.repositories.GamePlayerRepository;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GamePlayerRepositoryUtil {

    private final GamePlayerRepository gamePlayerRepository;

    public GamePlayer getGamePlayerByGameIdAndPlayerId(UUID gameId, UUID playerId) throws NotFoundException {
        return gamePlayerRepository.findGamePlayerByGameIdAndPlayerId(gameId, playerId)
                .orElseThrow(NotFoundException::new);
    }
}
