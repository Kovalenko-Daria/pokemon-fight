package ru.kovalenko.pokemon_fight.services;

import org.springframework.stereotype.Service;
import ru.kovalenko.pokemon_fight.model.PlayerDTO;

import java.util.Optional;
import java.util.UUID;

public interface PlayerService {

    Optional<PlayerDTO> findPlayerByNickname(PlayerDTO playerDTO);

    Optional<PlayerDTO> findPlayerById(UUID playerId);
}
