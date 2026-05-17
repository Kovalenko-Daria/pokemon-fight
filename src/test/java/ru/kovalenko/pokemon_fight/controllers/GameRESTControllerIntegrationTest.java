package ru.kovalenko.pokemon_fight.controllers;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import ru.kovalenko.pokemon_fight.entities.Player;
import ru.kovalenko.pokemon_fight.entities.PlayerPokemon;
import ru.kovalenko.pokemon_fight.entities.Pokemon;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.model.GameDTO;
import ru.kovalenko.pokemon_fight.model.GameType;
import ru.kovalenko.pokemon_fight.model.PokemonType;
import ru.kovalenko.pokemon_fight.model.StartGameDTO;
import ru.kovalenko.pokemon_fight.repositories.*;
import ru.kovalenko.pokemon_fight.services.GameServiceImpl;
import ru.kovalenko.pokemon_fight.services.PlayerServiceImpl;
import ru.kovalenko.pokemon_fight.services.ShopServiceImpl;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class GameRESTControllerIntegrationTest {

    @Autowired
    private GameRESTController gameRESTController;

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private PlayerLevelRepository playerLevelRepository;

    @Autowired
    private PokemonRepository pokemonRepository;

    @Autowired
    private PokemonLevelRepository pokemonLevelRepository;

    @Autowired
    private PlayerPokemonRepository playerPokemonRepository;

    @Rollback
    @Transactional
    @Test
    void testStartGame() throws NotFoundException {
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
                .name(ShopServiceImpl.NEW_POKEMON_NAME)
                .pokemonLevel(pokemonLevelRepository.findByNumber(ShopServiceImpl.START_POKEMON_LEVEL))
                .winAmt(0)
                .build());
        StartGameDTO testStartGameDTO = StartGameDTO.builder()
                .playerPokemonId(playerPokemon.getId())
                .gameType(GameType.COMPUTER)
                .build();
        ResponseEntity<GameDTO> newGame = gameRESTController.startGame(testStartGameDTO);
        assertTrue(newGame.hasBody());
        assertNotNull(newGame.getHeaders().getLocation());
        assertNotNull(newGame.getBody().getId());
        assertEquals(GameServiceImpl.NEW_GAME_STATUS, newGame.getBody().getStatus());
        assertEquals(testStartGameDTO.getGameType(), newGame.getBody().getType());
        assertNull(newGame.getBody().getWinnerPlayerDTO());
    }
}