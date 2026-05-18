package ru.kovalenko.pokemon_fight.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.Player;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.repositories.PlayerRepository;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PlayerRepositoryUtil {
    private final PlayerRepository playerRepository;

    public Player getPlayerByPlayerId(UUID playerId) throws NotFoundException {
        return playerRepository.findById(playerId)
                .orElseThrow(NotFoundException::new);
    }
}
