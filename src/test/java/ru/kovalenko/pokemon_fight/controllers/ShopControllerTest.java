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
import ru.kovalenko.pokemon_fight.model.PlayerPokemonBuyDTO;
import ru.kovalenko.pokemon_fight.model.PlayerPokemonDTO;
import ru.kovalenko.pokemon_fight.model.PokemonType;
import ru.kovalenko.pokemon_fight.services.ShopService;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ShopController.class)
@ActiveProfiles("test")
class ShopControllerTest {
    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ShopService shopService;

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

}