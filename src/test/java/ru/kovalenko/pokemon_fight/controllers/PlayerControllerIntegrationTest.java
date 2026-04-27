package ru.kovalenko.pokemon_fight.controllers;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import ru.kovalenko.pokemon_fight.entities.BuyTransaction;
import ru.kovalenko.pokemon_fight.entities.Player;
import ru.kovalenko.pokemon_fight.entities.PlayerPokemon;
import ru.kovalenko.pokemon_fight.entities.Pokemon;
import ru.kovalenko.pokemon_fight.model.PlayerDTO;
import ru.kovalenko.pokemon_fight.model.PlayerPokemonDTO;
import ru.kovalenko.pokemon_fight.model.PokemonDTO;
import ru.kovalenko.pokemon_fight.model.PokemonType;
import ru.kovalenko.pokemon_fight.repositories.*;
import ru.kovalenko.pokemon_fight.services.PlayerService;
import ru.kovalenko.pokemon_fight.services.PlayerServiceImpl;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class PlayerControllerIntegrationTest {

    @Autowired
    PlayerController playerController;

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

    @Test
    void testGetPlayerById() {
        Player player = playerRepository.findAll().getFirst();
        PlayerDTO playerDTO = playerController.getPlayerById(player.getId());
        assertNotNull(playerDTO);
    }

    @Test
    void testGetPlayerByNickname() {
        Player player = playerRepository.findAll().getFirst();
        PlayerDTO nickNamePlayerDTO = PlayerDTO.builder().nickname(player.getNickname()).build();
        PlayerDTO playerDTO = playerController.getPlayerByNickname(nickNamePlayerDTO);
        assertNotNull(playerDTO);
        assertEquals(nickNamePlayerDTO.getNickname(), playerDTO.getNickname());
    }

    @Rollback
    @Transactional
    @Test
    void testRegisterPlayer() {
        String name = "testUser";
        PlayerDTO playerDTO = PlayerDTO.builder().nickname(name).build();
        ResponseEntity<PlayerDTO> createdPlayer = playerController.postPlayer(playerDTO);
        assertTrue(createdPlayer.hasBody());
        assertEquals(playerDTO.getNickname(), createdPlayer.getBody().getNickname());
        assertEquals("http://localhost:8080" + PlayerController.PLAYER_PATH + "/" + createdPlayer.getBody().getId(), createdPlayer.getHeaders().getLocation().toString());
        assertNotNull(playerController.getPlayerById(createdPlayer.getBody().getId()));
        assertEquals(name, createdPlayer.getBody().getNickname());
        assertEquals(PlayerServiceImpl.START_SCORE, createdPlayer.getBody().getScore());
        assertEquals(PlayerServiceImpl.START_COIN_AMT, createdPlayer.getBody().getCoinAmt());
        assertEquals(PlayerServiceImpl.START_PLAYER_LEVEL, createdPlayer.getBody().getPlayerLevel());
    }

    @Rollback
    @Transactional
    @Test
    void testGetPlayerPokemons() {
        Player player = playerRepository.save(Player.builder()
                        .nickname("testUser")
                        .playerLevel(playerLevelRepository.findByNumber(PlayerServiceImpl.START_PLAYER_LEVEL))
                        .score(0)
                        .coinAmt(1000)
                .build());
        Pokemon pokemon = pokemonRepository.findByPokemonType(PokemonType.FIRE);
        playerPokemonRepository.save(PlayerPokemon.builder()
                .player(player)
                .pokemon(pokemon)
                        .name(PlayerServiceImpl.NEW_POKEMON_NAME)
                        .pokemonLevel(pokemonLevelRepository.findByNumber(PlayerServiceImpl.START_POKEMON_LEVEL))
                .build());
        List<PlayerPokemonDTO> playerPokemonList = playerController.getPlayerPokemonList(player.getId());
        assertFalse(playerPokemonList.isEmpty());
        assertEquals(1, playerPokemonList.size());
        assertEquals(pokemon.getPokemonType(), playerPokemonList.get(0).getPokemonType());
    }

    @Rollback
    @Transactional
    @Test
    void testGetPlayerPokemon() {
        Player player = playerRepository.save(Player.builder()
                .nickname("testUser")
                .playerLevel(playerLevelRepository.findByNumber(PlayerServiceImpl.START_PLAYER_LEVEL))
                .score(0)
                .coinAmt(1000)
                .build());
        Pokemon pokemon = pokemonRepository.findByPokemonType(PokemonType.FIRE);
        PlayerPokemon playerPokemon = playerPokemonRepository.save(PlayerPokemon.builder()
                .player(player)
                .pokemon(pokemon)
                .name(PlayerServiceImpl.NEW_POKEMON_NAME)
                .pokemonLevel(pokemonLevelRepository.findByNumber(PlayerServiceImpl.START_POKEMON_LEVEL))
                .build());
        PlayerPokemonDTO playerPokemonDTO = playerController.getPlayerPokemon(playerPokemon.getId());
        assertNotNull(playerPokemonDTO);
        assertEquals(pokemon.getPokemonType(), playerPokemonDTO.getPokemonType());
    }

    @Rollback
    @Transactional
    @Test
    void testBuyPlayerPokemon() {
        Player player = playerRepository.save(Player.builder()
                .nickname("testUser")
                .playerLevel(playerLevelRepository.findByNumber(PlayerServiceImpl.START_PLAYER_LEVEL))
                .score(0)
                .coinAmt(1000)
                .build());
        Pokemon pokemon = pokemonRepository.save(Pokemon.builder().pokemonType(PokemonType.FIRE).price(100).build());
        PlayerPokemonDTO playerPokemon = playerController.buyPlayerPokemon(player.getId(), pokemon.getId()).getBody();
        assertNotNull(playerPokemon);
        assertEquals(pokemon.getPokemonType(), playerPokemon.getPokemonType());
        assertEquals(PlayerServiceImpl.NEW_POKEMON_NAME, playerPokemon.getName());
        assertEquals(PlayerServiceImpl.START_POKEMON_LEVEL, playerPokemon.getPokemonLevel());
        assertEquals(PokemonType.FIRE, playerPokemon.getPokemonType());
        assertNotNull(playerPokemon.getTransactionId());
        assertTrue(buyTransactionRepository.findById(playerPokemon.getTransactionId()).isPresent());
    }

}