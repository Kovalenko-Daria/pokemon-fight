package ru.kovalenko.pokemon_fight.services;

import org.springframework.stereotype.Service;
import ru.kovalenko.pokemon_fight.controllers.InvalidDataException;
import ru.kovalenko.pokemon_fight.model.PlayerDTO;

import java.util.Optional;
import java.util.UUID;

public interface PlayerService {

    Optional<PlayerDTO> getPlayerByNickname(PlayerDTO playerDTO);

    Optional<PlayerDTO> getPlayerById(UUID playerId);

    PlayerDTO postPlayer(PlayerDTO playerDTO) throws InvalidDataException;
}
