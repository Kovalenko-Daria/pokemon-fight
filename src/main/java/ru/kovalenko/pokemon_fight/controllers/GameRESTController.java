package ru.kovalenko.pokemon_fight.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.util.UriComponentsBuilder;
import ru.kovalenko.pokemon_fight.configs.WebSocketConfig;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableGameException;
import ru.kovalenko.pokemon_fight.model.GameDTO;
import ru.kovalenko.pokemon_fight.model.StartGameDTO;
import ru.kovalenko.pokemon_fight.services.GameService;

import java.net.URI;

/**
 * REST controller for creating new game.
 *
 * @author da.d.kovalenko
 * @see RestController
 * @see GameService
 */

@Slf4j
@RestController
@RequiredArgsConstructor
public class GameRESTController {

    /**
     * Path for REST game controller.
     */
    public static final String START_GAME_PATH = "/api/v1/game/start";

    /**
     * Service with game business logic.
     */
    private final GameService gameService;

    /**
     * Handles request to start game.
     *
     * @param startGameDTO necessary data for creating new game
     */
    @PostMapping(START_GAME_PATH)
    public ResponseEntity<Void> startGame(@RequestBody @Validated StartGameDTO startGameDTO) throws NotFoundException, UnavailableGameException {
        GameDTO gameDTO = gameService.startGame(startGameDTO);
        log.info("Game " + gameDTO.getId() + " is created");
        URI location = ServletUriComponentsBuilder
                .fromCurrentServletMapping()
                .port(8080)
                .path(WebSocketConfig.PLAYER_PREFIX + GameWSController.JOIN_GAME_PATH.replace("{gameId}", gameDTO.getId().toString()))
                .build()
                .toUri();
        return ResponseEntity.created(location)
                .build();
    }
}
