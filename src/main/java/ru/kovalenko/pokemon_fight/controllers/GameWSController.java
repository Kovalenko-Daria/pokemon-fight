package ru.kovalenko.pokemon_fight.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.model.GameActionDTO;
import ru.kovalenko.pokemon_fight.model.GameStatus;
import ru.kovalenko.pokemon_fight.services.GameService;

import java.util.UUID;

@Slf4j
@Controller
@RequiredArgsConstructor
public class GameWSController {

    public static final String JOIN_GAME_PATH = "/join/{gameId}";
    public static final String MOVE_GAME_PATH = "/move/{gameId}";
    public static final String GAME_UPDATE_PATH = "/game/update/";

    private final GameService gameService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @MessageMapping(JOIN_GAME_PATH)
    public void joinGame(@PathVariable UUID gameId) {
        GameStatus gameStatus = GameStatus.NOT_EXISTING;
        try {
            gameStatus = gameService.getGameStatus(gameId);
            log.info("Game " + gameId + " is joined");
        }
        catch (NotFoundException e) {
            log.info("Game " + gameId + " not found");
        }
        messagingTemplate.convertAndSend(GAME_UPDATE_PATH + gameId, gameStatus);
    }

    @MessageMapping(MOVE_GAME_PATH)
    public void moveGame(@PathVariable UUID gameId,
                         @Payload GameActionDTO playerGameActionDTO) {
        GameStatus gameStatus = GameStatus.NOT_EXISTING;
        try {
            gameStatus = gameService.getGameStatus(gameId);
            log.info("Game " + gameId + " is moved");
        }
        catch (NotFoundException e) {
            log.info("Game " + gameId + " not found");
        }
        messagingTemplate.convertAndSend(GAME_UPDATE_PATH + gameId, gameStatus);
    }

}
