package ru.kovalenko.pokemon_fight.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import ru.kovalenko.pokemon_fight.model.GameActionDTO;
import ru.kovalenko.pokemon_fight.model.GameDataDTO;
import ru.kovalenko.pokemon_fight.services.GameService;

import java.util.UUID;

@Slf4j
@Controller
@RequiredArgsConstructor
public class GameWSController {

    public static final String JOIN_GAME_PATH = "/game/join/{gameId}";
    public static final String MOVE_GAME_PATH = "/game/move/{gameId}";
    public static final String GAME_UPDATE_PATH = "/game/update/";
    public static final String MOVE_COMPUTER_PATH = "game/move/computer/";

    private final GameService gameService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @MessageMapping(JOIN_GAME_PATH)
    public void joinGame(@DestinationVariable UUID gameId) {
        System.out.println(gameId);
        GameDataDTO gameData = gameService.getGameData(gameId);
        messagingTemplate.convertAndSend(GAME_UPDATE_PATH + gameId, gameData);
    }

    @MessageMapping(MOVE_GAME_PATH)
    public void moveGame(@DestinationVariable UUID gameId,
                         @Payload @Validated GameActionDTO playerGameActionDTO) {
        GameDataDTO gameData = gameService.movePlayer(playerGameActionDTO);
        messagingTemplate.convertAndSend(GAME_UPDATE_PATH + gameId, gameData);
    }

}
