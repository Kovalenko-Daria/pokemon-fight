package ru.kovalenko.pokemon_fight.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.kovalenko.pokemon_fight.exceptions.InvalidDataException;
import ru.kovalenko.pokemon_fight.exceptions.NotEnoughMoneyException;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.model.*;
import ru.kovalenko.pokemon_fight.services.PlayerService;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.hamcrest.core.Is.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import static org.mockito.BDDMockito.willThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PlayerController.class)
@ActiveProfiles("test")
class PlayerControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    PlayerService playerService;

    ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
    }

    @Test
    void testGetPlayerById() throws Exception {
        PlayerDTO testPlayerDTO = getTestPlayerDTO();

        given(playerService.getPlayerById(testPlayerDTO.getId())).willReturn(Optional.of(testPlayerDTO));

        mockMvc.perform(get(PlayerController.PLAYER_ID_PATH, testPlayerDTO.getId())
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(testPlayerDTO.getId().toString())))
                .andExpect(jsonPath("$.nickname", is(testPlayerDTO.getNickname())));
    }

    @Test
    void testGetPlayerByIdNotFound() throws Exception {

        given(playerService.getPlayerById(any(UUID.class))).willReturn(Optional.empty());

        mockMvc.perform(get(PlayerController.PLAYER_ID_PATH, UUID.randomUUID())
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetPlayerByNickname() throws Exception {
        PlayerDTO testPlayerDTO = getTestPlayerDTO();
        PlayerDTO testNicknamePlayerDTO = getTestNicknamePlayerDTO();

        given(playerService.getPlayerByNickname(testNicknamePlayerDTO)).willReturn(Optional.of(testPlayerDTO));

        mockMvc.perform(post(PlayerController.PLAYER_ENTRY_PATH)
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testNicknamePlayerDTO)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(testPlayerDTO.getId().toString())))
                .andExpect(jsonPath("$.nickname", is(testPlayerDTO.getNickname())));
    }

    @Test
    void testGetPlayerByNicknameNotFound() throws Exception {

        given(playerService.getPlayerByNickname(any(PlayerDTO.class))).willReturn(Optional.empty());

        mockMvc.perform(post(PlayerController.PLAYER_ENTRY_PATH)
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(getTestNicknamePlayerDTO())))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetPlayerByNicknameInvalidParam() throws Exception {

        mockMvc.perform(post(PlayerController.PLAYER_ENTRY_PATH)
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(PlayerDTO.builder().build())))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testPostPlayer() throws Exception {

        PlayerDTO testPlayerDTO = getTestPlayerDTO();

        given(playerService.postPlayer(any(PlayerDTO.class))).willReturn(testPlayerDTO);

        mockMvc.perform(post(PlayerController.PLAYER_REGISTER_PATH)
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(getTestNicknamePlayerDTO())))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"));
    }

    @Test
    void testPostPlayerDoubleInvalid() throws Exception {

        given(playerService.postPlayer(any(PlayerDTO.class))).willThrow(new InvalidDataException());

        mockMvc.perform(post(PlayerController.PLAYER_REGISTER_PATH)
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(getTestNicknamePlayerDTO())))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetPlayerPokemons() throws Exception {

        given(playerService.getPlayerPokemons(any(UUID.class))).willReturn(getPlayerPokemonDTOList());

        mockMvc.perform(get(PlayerController.PLAYER_ID_POKEMON_PATH, UUID.randomUUID())
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(org.springframework.http.MediaType.APPLICATION_JSON));
    }

    @Test
    void testGetPlayerPokemonsNotFound() throws Exception {

        given(playerService.getPlayerPokemons(any(UUID.class))).willThrow(new NotFoundException());

        mockMvc.perform(get(PlayerController.PLAYER_ID_POKEMON_PATH, UUID.randomUUID())
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void testChangePlayerPokemonName() throws Exception {

        given(playerService.changePlayerPokemon(any(PlayerPokemonDTO.class))).willReturn(getPlayerPokemonDTOList());

        mockMvc.perform(patch(PlayerController.PLAYER_POKEMON_PATH)
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(getPlayerPokemonDTO())))
                .andExpect(status().isOk())
                .andExpect(content().contentType(org.springframework.http.MediaType.APPLICATION_JSON));
    }

    @Test
    void testChangePlayerPokemonNotFound() throws Exception {

        given(playerService.changePlayerPokemon(any(PlayerPokemonDTO.class))).willThrow(new NotFoundException());

        mockMvc.perform(patch(PlayerController.PLAYER_POKEMON_PATH)
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(getPlayerPokemonDTO())))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetPlayerSkills() throws Exception {

        given(playerService.getPlayerSkills(any(UUID.class))).willReturn(getPlayerSkillDTOList());

        mockMvc.perform(get(PlayerController.PLAYER_ID_SKILL_PATH, UUID.randomUUID())
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(org.springframework.http.MediaType.APPLICATION_JSON));
    }

    @Test
    void testGetPlayerSkillsNotFound() throws Exception {

        given(playerService.getPlayerSkills(any(UUID.class))).willThrow(new NotFoundException());

        mockMvc.perform(get(PlayerController.PLAYER_ID_SKILL_PATH, UUID.randomUUID())
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetPlayerGames() throws Exception {

        given(playerService.getPlayerCurrentGames(any(UUID.class))).willReturn(getGameDTOList());

        mockMvc.perform(get(PlayerController.PLAYER_CURRENT_GAME_PATH, UUID.randomUUID())
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(org.springframework.http.MediaType.APPLICATION_JSON));
    }

    @Test
    void testGetPlayerGamesNotFound() throws Exception {

        given(playerService.getPlayerCurrentGames(any(UUID.class))).willThrow(new NotFoundException());

        mockMvc.perform(get(PlayerController.PLAYER_CURRENT_GAME_PATH, UUID.randomUUID())
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetPlayerTop() throws Exception {

        given(playerService.getPlayerTop(any(Integer.class), any(Integer.class))).willReturn(List.of());

        mockMvc.perform(get(PlayerController.PLAYER_TOP_PATH)
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(org.springframework.http.MediaType.APPLICATION_JSON));
    }

    PlayerDTO getTestPlayerDTO() {
        return PlayerDTO.builder()
                .id(UUID.randomUUID())
                .nickname("testName")
                .build();
    }

    PlayerDTO getTestNicknamePlayerDTO() {
        return PlayerDTO.builder()
                .nickname("testName")
                .build();
    }

    PlayerPokemonDTO getPlayerPokemonDTO() {
        return PlayerPokemonDTO.builder()
                        .id(UUID.randomUUID())
                        .name("testName")
                        .pokemonType(PokemonType.FIRE)
                        .pokemonLevel(1)
                        .transactionId(UUID.randomUUID())
                        .build();
    }

    List<PlayerPokemonDTO> getPlayerPokemonDTOList() {
        return List.of(getPlayerPokemonDTO());
    }

    List<PlayerSkillDTO> getPlayerSkillDTOList() {
        return List.of(
                PlayerSkillDTO.builder()
                        .id(UUID.randomUUID())
                        .skill(SkillDTO.builder().build())
                        .buyTransactionId(UUID.randomUUID())
                        .status(SkillStatus.NEW)
                        .playerId(UUID.randomUUID())
                        .build()
        );
    }

    List<GameDTO> getGameDTOList() {
        return List.of(
                GameDTO.builder()
                        .id(UUID.randomUUID())
                        .type(GameType.COMPUTER)
                        .status(GameStatus.IN_PROGRESS)
                        .build()
        );
    }
}