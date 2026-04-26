package ru.kovalenko.pokemon_fight.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ru.kovalenko.pokemon_fight.model.PlayerDTO;
import ru.kovalenko.pokemon_fight.services.PlayerService;

import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
@RestController
public class PlayerController {

    public static final String PLAYER_PATH = "/api/v1/player";

    public static final String PLAYER_ID_PATH = "/api/v1/player/{playerId}";

    private final PlayerService playerService;

    @GetMapping(PLAYER_PATH)
    public PlayerDTO getUserByNickname(@Validated @RequestBody PlayerDTO playerDTO) {
        log.info("Controller GET " + PLAYER_PATH + " got request for " + playerDTO.getNickname());
        return playerService.findPlayerByNickname(playerDTO).orElseThrow(NotFoundException::new);
    }

    @GetMapping(PLAYER_ID_PATH)
    public PlayerDTO getUserByNickname(@PathVariable UUID playerId) {
        log.info("Controller GET " + PLAYER_ID_PATH + " got request for " + playerId);
        return playerService.findPlayerById(playerId).orElseThrow(NotFoundException::new);
    }

}
