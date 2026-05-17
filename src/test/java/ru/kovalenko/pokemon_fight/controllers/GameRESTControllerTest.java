package ru.kovalenko.pokemon_fight.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.model.GameDTO;
import ru.kovalenko.pokemon_fight.model.GameStatus;
import ru.kovalenko.pokemon_fight.model.GameType;
import ru.kovalenko.pokemon_fight.model.StartGameDTO;
import ru.kovalenko.pokemon_fight.services.GameServiceImpl;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(GameRESTController.class)
@ActiveProfiles("test")
class GameRESTControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    GameServiceImpl gameService;

    ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
    }

    @Test
    void testStartGame() throws Exception {
        given(gameService.startGame(any(StartGameDTO.class))).willReturn(testGameDTO());

        mockMvc.perform(post(GameRESTController.START_GAME_PATH)
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testStartGameDTO())))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"));
    }

    @Test
    void testStartGameNotFound() throws Exception {
        given(gameService.startGame(any(StartGameDTO.class))).willThrow(new NotFoundException());

        mockMvc.perform(post(GameRESTController.START_GAME_PATH)
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testStartGameDTO())))
                .andExpect(status().isNotFound());
    }

    GameDTO testGameDTO() {
        return GameDTO.builder()
                .id(UUID.randomUUID())
                .type(GameType.COMPUTER)
                .status(GameStatus.NEW)
                .build();
    }

    StartGameDTO testStartGameDTO() {
        return StartGameDTO.builder()
                .playerPokemonId(UUID.randomUUID())
                .gameType(GameType.COMPUTER)
                .build();
    }
}