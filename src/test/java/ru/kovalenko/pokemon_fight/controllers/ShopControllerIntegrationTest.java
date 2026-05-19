package ru.kovalenko.pokemon_fight.controllers;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import ru.kovalenko.pokemon_fight.entities.*;
import ru.kovalenko.pokemon_fight.exceptions.NotEnoughMoneyException;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableItemException;
import ru.kovalenko.pokemon_fight.exceptions.WrongStatusException;
import ru.kovalenko.pokemon_fight.model.*;
import ru.kovalenko.pokemon_fight.repositories.*;
import ru.kovalenko.pokemon_fight.services.PlayerService;
import ru.kovalenko.pokemon_fight.services.ShopService;

import java.util.List;
import java.util.Optional;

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
    SkillRepository skillRepository;

    @Autowired
    PlayerLevelRepository playerLevelRepository;

    @Autowired
    PlayerSkillRepository playerSkillRepository;

    @Autowired
    PokemonTransactionRepository pokemonTransactionRepository;

    @Autowired
    SkillTransactionRepository skillTransactionRepository;


    @Rollback
    @Transactional
    @Test
    void testBuyPlayerPokemon() throws NotFoundException, NotEnoughMoneyException, UnavailableItemException {
        Player player = playerRepository.save(getPlayer());
        Pokemon pokemon = pokemonRepository.save(Pokemon.builder()
                .pokemonType(PokemonType.FIRE)
                .price(100)
                .imageName("123")
                .available(true)
                .build());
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
        Optional<PokemonTransaction> transaction = pokemonTransactionRepository.findById(playerPokemon.getTransactionId());
        assertTrue(transaction.isPresent());
        assertEquals(TransactionType.BUY_POKEMON, transaction.get().getType());
    }

    @Rollback
    @Transactional
    @Test
    void testBuyPlayerSkill() throws NotEnoughMoneyException, NotFoundException {
        Player player = playerRepository.save(getPlayer());
        Skill skill = skillRepository.save(Skill.builder()
                .name("testSkill")
                .heal(10)
                .harm(10)
                .price(100)
                .build());
        PlayerSkillBuyDTO playerSkillBuyDTO = PlayerSkillBuyDTO.builder()
                .playerId(player.getId())
                .skillId(skill.getId())
                .build();
        PlayerSkillDTO playerSkill = shopController.buySkill(playerSkillBuyDTO).getBody();
        assertNotNull(playerSkill);
        assertEquals(skill.getName(), playerSkill.getSkill().getName());
        assertEquals(SkillStatus.NEW, playerSkill.getStatus());
        assertNotNull(playerSkill.getBuyTransactionId());
        Optional<SkillTransaction> transaction = skillTransactionRepository.findById(playerSkill.getBuyTransactionId());
        assertTrue(transaction.isPresent());
        assertEquals(TransactionType.BUY_SKILL, transaction.get().getType());
    }

    @Rollback
    @Transactional
    @Test
    void testReturnPlayerSkill() throws NotEnoughMoneyException, NotFoundException, WrongStatusException {
        Player player = playerRepository.save(getPlayer());
        Skill skill = skillRepository.save(Skill.builder()
                .name("testSkill")
                .heal(10)
                .harm(10)
                .price(100)
                .build());
        PlayerSkillBuyDTO playerSkillBuyDTO = PlayerSkillBuyDTO.builder()
                .playerId(player.getId())
                .skillId(skill.getId())
                .build();
        PlayerSkillDTO playerSkill = shopController.buySkill(playerSkillBuyDTO).getBody();
        shopController.returnSkill(playerSkill.getId());
        Optional<PlayerSkill> playerSkillReturned = playerSkillRepository.findById(playerSkill.getId());
        assertTrue(playerSkillReturned.isPresent());
        assertEquals(SkillStatus.RETURNED, playerSkillReturned.get().getStatus());
        assertNotNull(playerSkillReturned.get().getReturnTransaction());
        Optional<SkillTransaction> transaction = skillTransactionRepository.findById(playerSkillReturned.get().getReturnTransaction().getId());
        assertTrue(transaction.isPresent());
        assertEquals(TransactionType.RETURN_SKILL, transaction.get().getType());
    }

    @Rollback
    @Transactional
    @Test
    void testGetAllSkills() {
        List<SkillDTO> allSkills = shopController.getAllSkills();
        assertEquals(skillRepository.findAll().size(), allSkills.size());
    }

    @Rollback
    @Transactional
    @Test
    void testGetAllPokemon() {
        List<PokemonDTO> allPokemons = shopController.getAllPokemons();
        assertEquals(pokemonRepository.findAll().size(), allPokemons.size());
    }

    Player getPlayer() {
        return Player.builder()
                .nickname("testUser")
                .playerLevel(playerLevelRepository.findByNumber(PlayerService.START_PLAYER_LEVEL))
                .score(0)
                .coinAmt(1000)
                .build();
    }

}