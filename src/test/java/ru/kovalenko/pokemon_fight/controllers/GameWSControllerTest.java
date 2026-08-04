package ru.kovalenko.pokemon_fight.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.test.util.ReflectionTestUtils;
import ru.kovalenko.pokemon_fight.utils.GameActionUtil;
import ru.kovalenko.pokemon_fight.model.*;
import ru.kovalenko.pokemon_fight.services.GameService;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameWSControllerTest {

    @Mock
    private GameService gameService;

    @Mock
    private GameActionUtil actionMapper;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private GameWSController controller;

    private UUID gameId;
    private GameDataWSDTO gameData;

    @BeforeEach
    void setUp() {
        gameId = UUID.randomUUID();
        gameData = new GameDataWSDTO();
        ReflectionTestUtils.setField(controller, "messagingTemplate", messagingTemplate);
    }

    @Test
    void testJoinGame() throws Exception {
        JoinGameDTO joinGameDTO = new JoinGameDTO();
        joinGameDTO.setPlayerId(UUID.randomUUID());
        
        given(gameService.joinGame(gameId, joinGameDTO)).willReturn(gameData);
        given(gameService.getGameData(gameId)).willReturn(gameData);
        given(objectMapper.writeValueAsString(any())).willReturn("{\"type\":\"GAME_UPDATE\"}");

        controller.joinGame(gameId, joinGameDTO, null);

        verify(gameService).joinGame(gameId, joinGameDTO);
        verify(gameService).getGameData(gameId);

        ArgumentCaptor<WSMessageDTO> messageCaptor = ArgumentCaptor.forClass(WSMessageDTO.class);
        ArgumentCaptor<String> destinationCaptor = ArgumentCaptor.forClass(String.class);

        verify(messagingTemplate).convertAndSend(destinationCaptor.capture(), messageCaptor.capture());

        assertEquals(GameWSController.GAME_UPDATE_PATH + gameId, destinationCaptor.getValue());
        WSMessageDTO capturedMessage = messageCaptor.getValue();
        assertNotNull(capturedMessage);
        assertEquals(WSMessageType.GAME_UPDATE, capturedMessage.getType());
        assertEquals(gameData, capturedMessage.getData());
    }

    @Test
    void testMoveGame() throws Exception {
        GameActionDTO actionDTO = new GameActionDTO();
        actionDTO.setGameId(gameId);
        actionDTO.setAttackPlayerPokemonId(UUID.randomUUID());
        actionDTO.setAttackSkillId(UUID.randomUUID());
        actionDTO.setDefensePlayerPokemonId(UUID.randomUUID());

        SkillDTO skillDTO = SkillDTO.builder()
                .id(UUID.randomUUID())
                .name("Test Skill")
                .heal(0)
                .harm(100)
                .price(0)
                .cooldown(1)
                .imageName("test.png")
                .build();

        GameActionWSDTO wsActionDTO = new GameActionWSDTO();
        wsActionDTO.setAttackPlayerPokemonId(actionDTO.getAttackPlayerPokemonId());
        wsActionDTO.setAttackSkill(skillDTO);
        wsActionDTO.setDefensePlayerPokemonId(actionDTO.getDefensePlayerPokemonId());

        GameDataWSDTO updatedGameData = new GameDataWSDTO();

        given(actionMapper.gameActionDTOToWSDTO(actionDTO)).willReturn(wsActionDTO);
        given(gameService.movePlayer(actionDTO)).willReturn(updatedGameData);
        given(objectMapper.writeValueAsString(any())).willReturn("{\"type\":\"MOVE\"}");

        controller.moveGame(gameId, actionDTO);

        verify(gameService).movePlayer(actionDTO);
        verify(actionMapper).gameActionDTOToWSDTO(actionDTO);
        verify(messagingTemplate, times(2)).convertAndSend(anyString(), any(WSMessageDTO.class));

        ArgumentCaptor<String> destinationCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<WSMessageDTO> messageCaptor = ArgumentCaptor.forClass(WSMessageDTO.class);

        verify(messagingTemplate, times(2)).convertAndSend(destinationCaptor.capture(), messageCaptor.capture());

        assertEquals(2, destinationCaptor.getAllValues().size());
        assertEquals(GameWSController.GAME_UPDATE_PATH + gameId, destinationCaptor.getAllValues().get(0));
        assertEquals(GameWSController.GAME_UPDATE_PATH + gameId, destinationCaptor.getAllValues().get(1));

        WSMessageDTO firstMessage = messageCaptor.getAllValues().get(0);
        assertEquals(WSMessageType.GAME_MOVE, firstMessage.getType());
        assertEquals(wsActionDTO, firstMessage.getData());

        WSMessageDTO secondMessage = messageCaptor.getAllValues().get(1);
        assertEquals(WSMessageType.GAME_UPDATE, secondMessage.getType());
        assertEquals(updatedGameData, secondMessage.getData());
    }
}