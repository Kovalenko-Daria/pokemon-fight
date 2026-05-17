package ru.kovalenko.pokemon_fight.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.kovalenko.pokemon_fight.exceptions.NotEnoughMoneyException;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.exceptions.WrongStatusException;
import ru.kovalenko.pokemon_fight.model.*;
import ru.kovalenko.pokemon_fight.services.ShopServiceImpl;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ShopController.class)
@ActiveProfiles("test")
class ShopControllerTest {
    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ShopServiceImpl shopService;

    ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
    }

    @Test
    void testBuyPokemon() throws Exception {

        given(shopService.buyPokemon(any(PlayerPokemonBuyDTO.class))).willReturn(getPlayerPokemonDTO());

        mockMvc.perform(post(ShopController.SHOP_BUY_POKEMON_PATH)
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(getPlayerPokemonBuyDTO())))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(org.springframework.http.MediaType.APPLICATION_JSON));
    }

    @Test
    void testBuyPlayerPokemonNoMoney() throws Exception {

        given(shopService.buyPokemon(any(PlayerPokemonBuyDTO.class))).willThrow(new NotEnoughMoneyException());

        mockMvc.perform(post(ShopController.SHOP_BUY_POKEMON_PATH)
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(getPlayerPokemonBuyDTO())))
                .andExpect(status().isPaymentRequired());
    }

    @Test
    void testBuyPlayerPokemonNotFound() throws Exception {

        given(shopService.buyPokemon(any(PlayerPokemonBuyDTO.class))).willThrow(new NotFoundException());

        mockMvc.perform(post(ShopController.SHOP_BUY_POKEMON_PATH)
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(getPlayerPokemonBuyDTO())))
                .andExpect(status().isNotFound());
    }

    @Test
    void testBuySkill() throws Exception {

        given(shopService.buySkill(any(PlayerSkillBuyDTO.class))).willReturn(getPlayerSkillDTO());

        mockMvc.perform(post(ShopController.SHOP_BUY_SKILL_PATH)
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(getPlayerSkillBuyDTO())))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(org.springframework.http.MediaType.APPLICATION_JSON));
    }

    @Test
    void testBuyPlayerSkillNoMoney() throws Exception {

        given(shopService.buySkill(any(PlayerSkillBuyDTO.class))).willThrow(new NotEnoughMoneyException());

        mockMvc.perform(post(ShopController.SHOP_BUY_SKILL_PATH)
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(getPlayerSkillBuyDTO())))
                .andExpect(status().isPaymentRequired());
    }

    @Test
    void testBuyPlayerSkillNotFound() throws Exception {

        given(shopService.buySkill(any(PlayerSkillBuyDTO.class))).willThrow(new NotFoundException());

        mockMvc.perform(post(ShopController.SHOP_BUY_SKILL_PATH)
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(getPlayerSkillBuyDTO())))
                .andExpect(status().isNotFound());
    }

    @Test
    void testReturnSkill() throws Exception {

        willDoNothing().given(shopService).returnSkill(any(UUID.class));

        mockMvc.perform(post(ShopController.SHOP_RETURN_SKILL_ID_PATH, UUID.randomUUID())
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

    @Test
    void testReturnPlayerSkillWrongStatus() throws Exception {

        willThrow(new WrongStatusException()).given(shopService).returnSkill(any(UUID.class));

        mockMvc.perform(post(ShopController.SHOP_RETURN_SKILL_ID_PATH, UUID.randomUUID())
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(status().isConflict());
    }

    @Test
    void testReturnPlayerSkillNotFound() throws Exception {

        willThrow(new NotFoundException()).given(shopService).returnSkill(any(UUID.class));

        mockMvc.perform(post(ShopController.SHOP_RETURN_SKILL_ID_PATH, UUID.randomUUID())
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetSkillList() throws Exception {

        given(shopService.getAllSkills()).willReturn(getAllSkillDTO());

        mockMvc.perform(get(ShopController.SHOP_BUY_SKILL_PATH)
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(org.springframework.http.MediaType.APPLICATION_JSON));
    }

    @Test
    void testGetPokemonList() throws Exception {

        given(shopService.getAllPokemons()).willReturn(getAllPokemonDTO());

        mockMvc.perform(get(ShopController.SHOP_BUY_POKEMON_PATH)
                        .accept(org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(org.springframework.http.MediaType.APPLICATION_JSON));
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

    PlayerPokemonBuyDTO getPlayerPokemonBuyDTO() {
        return PlayerPokemonBuyDTO.builder()
                .playerId(UUID.randomUUID())
                .pokemonId(UUID.randomUUID())
                .build();
    }

    PlayerSkillDTO getPlayerSkillDTO() {
        return PlayerSkillDTO.builder()
                .id(UUID.randomUUID())
                .skill(SkillDTO.builder().build())
                .buyTransactionId(UUID.randomUUID())
                .status(SkillStatus.NEW)
                .build();
    }

    PlayerSkillBuyDTO getPlayerSkillBuyDTO() {
        return PlayerSkillBuyDTO.builder()
                .playerId(UUID.randomUUID())
                .skillId(UUID.randomUUID())
                .build();
    }

    List<SkillDTO> getAllSkillDTO() {
        return List.of(
                SkillDTO.builder()
                        .price(100)
                        .heal(100)
                        .harm(0)
                        .name("test")
                        .build()
        );
    }

    List<PokemonDTO> getAllPokemonDTO() {
        return List.of(
                PokemonDTO.builder()
                        .imageName("123")
                        .price(100)
                        .pokemonType(PokemonType.GRASS)
                        .build()
        );
    }

}