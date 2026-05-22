package ru.kovalenko.pokemon_fight.controllers;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import ru.kovalenko.pokemon_fight.entities.Player;
import ru.kovalenko.pokemon_fight.entities.PlayerPokemon;
import ru.kovalenko.pokemon_fight.entities.Pokemon;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableGameException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableItemException;
import ru.kovalenko.pokemon_fight.exceptions.WrongAmountPokemonException;
import ru.kovalenko.pokemon_fight.model.*;
import ru.kovalenko.pokemon_fight.repositories.PlayerLevelRepository;
import ru.kovalenko.pokemon_fight.repositories.PlayerPokemonRepository;
import ru.kovalenko.pokemon_fight.repositories.PlayerRepository;
import ru.kovalenko.pokemon_fight.repositories.PokemonLevelRepository;
import ru.kovalenko.pokemon_fight.repositories.PokemonRepository;
import ru.kovalenko.pokemon_fight.services.GameService;
import ru.kovalenko.pokemon_fight.services.PlayerService;
import ru.kovalenko.pokemon_fight.services.ShopService;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test for WebSocket controller.
 * Tests that the controller integrates properly with GameService and database.
 * WebSocket messaging is tested indirectly through service layer verification.
 */

@SpringBootTest
@ActiveProfiles("test")
class GameWSControllerIntegrationTest {

    @Autowired
    private GameWSController gameWSController;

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

    @Autowired
    private GameService gameService;

    @Test
    @Rollback
    @Transactional
    void testJoinGame_verifyGameDataRetrieval() throws NotFoundException, UnavailableGameException {
        // Setup test data
        Player player = playerRepository.save(Player.builder()
                .nickname("testUser")
                .playerLevel(playerLevelRepository.findByNumber(PlayerService.START_PLAYER_LEVEL))
                .score(0)
                .coinAmt(1000)
                .build());
        Pokemon pokemon = pokemonRepository.findByPokemonType(PokemonType.FIRE);
        PlayerPokemon playerPokemon = playerPokemonRepository.save(PlayerPokemon.builder()
                .player(player)
                .pokemon(pokemon)
                .name(ShopService.NEW_POKEMON_NAME)
                .pokemonLevel(pokemonLevelRepository.findByNumber(ShopService.START_POKEMON_LEVEL))
                .winAmt(0)
                .build());

        // Start game
        StartGameDTO startGameDTO = StartGameDTO.builder()
                .size(1)
                .gameType(GameType.COMPUTER)
                .build();
        GameDTO gameDTO = gameService.startGame(startGameDTO);
        UUID gameId = gameDTO.getId();

        // Create join game DTO
        JoinGameDTO joinGameDTO = JoinGameDTO.builder()
                .playerId(player.getId())
                .playerPokemonIdList(List.of(playerPokemon.getId()))
                .build();

        // Test: joinGame should be able to retrieve game data without exceptions
        assertDoesNotThrow(() -> gameWSController.joinGame(gameId, joinGameDTO, StompHeaderAccessor.create(StompCommand.SEND)));

        // Verify game data can be retrieved
        GameDataWSDTO gameData = gameService.getGameData(gameId);
        assertNotNull(gameData);
        assertEquals(gameId, gameData.getGame().getId());
        assertEquals(2, gameData.getGame().getGamePokemonDTOList().size());
    }

    @Test
    @Rollback
    @Transactional
    void testMoveGame_verifyActionProcessing() throws NotFoundException, UnavailableGameException, WrongAmountPokemonException, UnavailableItemException {
        // Setup test data
        Player player = playerRepository.save(Player.builder()
                .nickname("testUser")
                .playerLevel(playerLevelRepository.findByNumber(PlayerService.START_PLAYER_LEVEL))
                .score(0)
                .coinAmt(1000)
                .build());
        Pokemon pokemon = pokemonRepository.findByPokemonType(PokemonType.FIRE);
        PlayerPokemon playerPokemon = playerPokemonRepository.save(PlayerPokemon.builder()
                .player(player)
                .pokemon(pokemon)
                .name(ShopService.NEW_POKEMON_NAME)
                .pokemonLevel(pokemonLevelRepository.findByNumber(ShopService.START_POKEMON_LEVEL))
                .winAmt(0)
                .build());

        // Start game
        StartGameDTO startGameDTO = StartGameDTO.builder()
                .size(1)
                .gameType(GameType.COMPUTER)
                .build();
        GameDTO gameDTO = gameService.startGame(startGameDTO);
        UUID gameId = gameDTO.getId();

        // Create join game DTO
        JoinGameDTO joinGameDTO = JoinGameDTO.builder()
                .playerId(player.getId())
                .playerPokemonIdList(List.of(playerPokemon.getId()))
                .build();

        // Test: joinGame should be able to retrieve game data without exceptions
        gameWSController.joinGame(gameId, joinGameDTO, StompHeaderAccessor.create(StompCommand.SEND));
        // Get game data for move action
        GameDataWSDTO gameData = gameService.getGameData(gameId);
        UUID attackPlayerPokemonId = playerPokemon.getId();
        UUID defensePlayerPokemonId = gameData.getGame().getGamePokemonDTOList()
                .stream()
                .filter(pokemonDTO -> !pokemonDTO.getPlayerPokemon().getId().equals(attackPlayerPokemonId))
                .findFirst()
                .get().getPlayerPokemon().getId();
        UUID attackSkillId = pokemon.getDefaultSkills().iterator().next().getId();

        // Create move action DTO
        GameActionDTO actionDTO = GameActionDTO.builder()
                .gameId(gameId)
                .attackPlayerPokemonId(attackPlayerPokemonId)
                .defensePlayerPokemonId(defensePlayerPokemonId)
                .attackSkillId(attackSkillId)
                .actionMode(GameActionMode.NORMAL)
                .build();

        // Test: moveGame should process action without exceptions
        assertDoesNotThrow(() -> gameWSController.moveGame(gameId, actionDTO));

        // Verify game state changed (hp should be different from initial)
        GameDataWSDTO updatedGameData = gameService.getGameData(gameId);
        assertNotNull(updatedGameData);
        
        // Verify at least one pokemon took damage or was healed
        boolean hpChanged = updatedGameData.getGame().getGamePokemonDTOList().stream()
                .anyMatch(pokemonDTO -> pokemonDTO.getHp() != GameService.GAME_POKEMON_HP);
        assertTrue(hpChanged, "At least one pokemon's HP should have changed after the move");
    }
}
