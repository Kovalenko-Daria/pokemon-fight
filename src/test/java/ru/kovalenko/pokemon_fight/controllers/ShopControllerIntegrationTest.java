package ru.kovalenko.pokemon_fight.controllers;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import ru.kovalenko.pokemon_fight.entities.Player;
import ru.kovalenko.pokemon_fight.entities.Pokemon;
import ru.kovalenko.pokemon_fight.model.PlayerPokemonBuyDTO;
import ru.kovalenko.pokemon_fight.model.PlayerPokemonDTO;
import ru.kovalenko.pokemon_fight.model.PokemonType;
import ru.kovalenko.pokemon_fight.repositories.*;
import ru.kovalenko.pokemon_fight.services.PlayerService;
import ru.kovalenko.pokemon_fight.services.ShopService;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class ShopControllerIntegrationTest {

    @Autowired
    ShopController shopController;

    @Autowired
    PlayerRepository playerRepository;

    @Autowired
    PokemonRepository pokemonRepository;

    @Autowired
    PlayerPokemonRepository playerPokemonRepository;

    @Autowired
    PlayerLevelRepository playerLevelRepository;

    @Autowired
    PokemonLevelRepository pokemonLevelRepository;

    @Autowired
    BuyTransactionRepository buyTransactionRepository;


    @Rollback
    @Transactional
    @Test
    void testBuyPlayerPokemon() {
        Player player = playerRepository.save(Player.builder()
                .nickname("testUser")
                .playerLevel(playerLevelRepository.findByNumber(PlayerService.START_PLAYER_LEVEL))
                .score(0)
                .coinAmt(1000)
                .build());
        Pokemon pokemon = pokemonRepository.save(Pokemon.builder().pokemonType(PokemonType.FIRE).price(100).build());
        PlayerPokemonBuyDTO playerPokemonBuyDTO = PlayerPokemonBuyDTO.builder()
                .playerId(player.getId())
                .pokemonId(pokemon.getId())
                .build();
        PlayerPokemonDTO playerPokemon = shopController.buyPokemon(playerPokemonBuyDTO).getBody();
        assertNotNull(playerPokemon);
        assertEquals(pokemon.getPokemonType(), playerPokemon.getPokemonType());
        assertEquals(ShopService.NEW_POKEMON_NAME, playerPokemon.getName());
        assertEquals(ShopService.START_POKEMON_LEVEL, playerPokemon.getPokemonLevel());
        assertEquals(PokemonType.FIRE, playerPokemon.getPokemonType());
        assertNotNull(playerPokemon.getTransactionId());
        assertTrue(buyTransactionRepository.findById(playerPokemon.getTransactionId()).isPresent());
    }

}