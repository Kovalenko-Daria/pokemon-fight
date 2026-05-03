package ru.kovalenko.pokemon_fight.controllers;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import ru.kovalenko.pokemon_fight.entities.*;
import ru.kovalenko.pokemon_fight.model.PlayerDTO;
import ru.kovalenko.pokemon_fight.model.PlayerPokemonDTO;
import ru.kovalenko.pokemon_fight.model.PlayerSkillDTO;
import ru.kovalenko.pokemon_fight.model.PlayerTopDTO;
import ru.kovalenko.pokemon_fight.model.PokemonType;
import ru.kovalenko.pokemon_fight.model.SkillStatus;
import ru.kovalenko.pokemon_fight.model.TransactionType;
import ru.kovalenko.pokemon_fight.repositories.*;
import ru.kovalenko.pokemon_fight.services.PlayerService;
import ru.kovalenko.pokemon_fight.services.ShopService;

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
    PlayerSkillRepository playerSkillRepository;

    @Autowired
    SkillRepository skillRepository;

    @Autowired
    TransactionRepository transactionRepository;

    @Test
    void testGetPlayerById() {
        Player player = playerRepository.findAll().getFirst();
        PlayerDTO playerDTO = playerController.getPlayerById(player.getId());
        assertNotNull(playerDTO);
    }

    @Test
    void testLoginPlayerByNickname() {
        Player player = playerRepository.findAll().getFirst();
        PlayerDTO nickNamePlayerDTO = PlayerDTO.builder().nickname(player.getNickname()).build();
        PlayerDTO playerDTO = playerController.postPlayerEnter(nickNamePlayerDTO);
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
        assertNotNull(createdPlayer.getHeaders().getLocation());
        assertNotNull(playerController.getPlayerById(createdPlayer.getBody().getId()));
        assertEquals(name, createdPlayer.getBody().getNickname());
        assertEquals(PlayerService.START_SCORE, createdPlayer.getBody().getScore());
        assertEquals(PlayerService.START_COIN_AMT, createdPlayer.getBody().getCoinAmt());
        assertEquals(PlayerService.START_PLAYER_LEVEL, createdPlayer.getBody().getPlayerLevel());
    }

    @Rollback
    @Transactional
    @Test
    void testGetPlayerPokemons() {
        Player player = playerRepository.save(Player.builder()
                        .nickname("testUser")
                        .playerLevel(playerLevelRepository.findByNumber(PlayerService.START_PLAYER_LEVEL))
                        .score(0)
                        .coinAmt(1000)
                .build());
        Pokemon pokemon = pokemonRepository.findByPokemonType(PokemonType.FIRE);
        playerPokemonRepository.save(PlayerPokemon.builder()
                .player(player)
                .pokemon(pokemon)
                        .name(ShopService.NEW_POKEMON_NAME)
                        .pokemonLevel(pokemonLevelRepository.findByNumber(ShopService.START_POKEMON_LEVEL))
                        .winAmt(0)
                .build());
        List<PlayerPokemonDTO> playerPokemonList = playerController.getPlayerPokemonList(player.getId());
        assertFalse(playerPokemonList.isEmpty());
        assertEquals(1, playerPokemonList.size());
        assertEquals(pokemon.getPokemonType(), playerPokemonList.get(0).getPokemonType());
    }

    @Rollback
    @Transactional
    @Test
    void testGetPlayerSkills() {
        Player player = playerRepository.save(Player.builder()
                        .nickname("testUserWithSkills")
                        .playerLevel(playerLevelRepository.findByNumber(PlayerService.START_PLAYER_LEVEL))
                        .score(0)
                        .coinAmt(1000)
                .build());
        Skill skill = new Skill();
        skill.setName("Test Skill");
        skill.setHeal(10);
        skill.setHarm(20);
        skill.setPrice(100);
        skillRepository.save(skill);
        Transaction transaction = transactionRepository.save(Transaction.builder()
                .payAmt(100)
                .type(TransactionType.BUY_SKILL)
                .build());
        PlayerSkill playerSkill = new PlayerSkill();
        playerSkill.setPlayer(player);
        playerSkill.setSkill(skill);
        playerSkill.setBuyTransaction(transaction);
        playerSkill.setStatus(SkillStatus.NEW);
        playerSkillRepository.save(playerSkill);
        List<PlayerSkillDTO> playerSkillList = playerController.getPlayerSkillList(player.getId());
        assertFalse(playerSkillList.isEmpty());
        assertEquals(1, playerSkillList.size());
        assertEquals(skill.getName(), playerSkillList.get(0).getSkill().getName());
        assertEquals(SkillStatus.NEW, playerSkillList.get(0).getStatus());
    }

    @Rollback
    @Transactional
    @Test
    void testGetPlayerTopList() {
        Player player1 = playerRepository.save(Player.builder()
                        .nickname("topPlayer1")
                        .playerLevel(playerLevelRepository.findByNumber(PlayerService.START_PLAYER_LEVEL))
                        .score(100)
                        .coinAmt(500)
                .build());
        Player player2 = playerRepository.save(Player.builder()
                        .nickname("topPlayer2")
                        .playerLevel(playerLevelRepository.findByNumber(2))
                        .score(200)
                        .coinAmt(600)
                .build());
        List<PlayerTopDTO> playerTopList = playerController.getPlayerTopList(5, 0);
        assertFalse(playerTopList.isEmpty());
        assertTrue(playerTopList.size() >= 2);
        PlayerTopDTO topPlayer = playerTopList.get(0);
        assertNotNull(topPlayer.getNickname());
        assertNotNull(topPlayer.getScore());
        assertNotNull(topPlayer.getPlayerLevel());
    }

}