package ru.kovalenko.pokemon_fight.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.kovalenko.pokemon_fight.exceptions.NotEnoughMoneyException;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableItemException;
import ru.kovalenko.pokemon_fight.exceptions.WrongStatusException;
import ru.kovalenko.pokemon_fight.model.*;
import ru.kovalenko.pokemon_fight.services.ShopService;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for buying and returning items.
 *
 * @author da.d.kovalenko
 * @see RestController
 * @see ShopService
 */

@Slf4j
@RequiredArgsConstructor
@RestController
public class ShopController {

    /**
     * Path for buying pokemon.
     */
    public static final String SHOP_BUY_POKEMON_PATH = "/api/v1/shop/buy/pokemon";
    /**
     * Path for buying skill.
     */
    public static final String SHOP_BUY_SKILL_PATH = "/api/v1/shop/buy/skill";
    /**
     * Path for returning skill.
     */
    public static final String SHOP_RETURN_SKILL_ID_PATH = "/api/v1/shop/return/skill/{playerSkillId}";
    /**
     * Service with shop business logic.
     */
    private final ShopService shopService;

    /**
     * Handles request to buy skill.
     *
     * @param playerSkillBuyDTO necessary data for buying skill
     */
    @PostMapping(SHOP_BUY_SKILL_PATH)
    public ResponseEntity<PlayerSkillDTO> buySkill(@RequestBody @Validated PlayerSkillBuyDTO playerSkillBuyDTO) throws NotEnoughMoneyException, NotFoundException {
        log.info("Controller POST " + SHOP_BUY_SKILL_PATH + " got request for "
                + playerSkillBuyDTO.getPlayerId()
                + " to buy " + playerSkillBuyDTO.getSkillId());
        PlayerSkillDTO newPlayerSkill = shopService.buySkill(playerSkillBuyDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(newPlayerSkill);
    }

    /**
     * Handles request to return list of all available skills to buy.
     */
    @GetMapping(SHOP_BUY_SKILL_PATH)
    public List<SkillDTO> getAllSkills() {
        log.info("Controller GET " + SHOP_BUY_SKILL_PATH + " got request");
        List<SkillDTO> skills = shopService.getAllSkills();
        return skills;
    }

    /**
     * Handles request to return skill to shop.
     *
     * @param playerSkillId identifier of returning skill
     */
    @PostMapping(SHOP_RETURN_SKILL_ID_PATH)
    public ResponseEntity<Void> returnSkill(@PathVariable UUID playerSkillId) throws WrongStatusException, NotFoundException {
        log.info("Controller POST " + SHOP_RETURN_SKILL_ID_PATH + " got request for " + playerSkillId);
        shopService.returnSkill(playerSkillId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Handles request to buy pokemon.
     *
     * @param playerPokemonBuyDTO necessary data for buying pokemon
     */
    @PostMapping(SHOP_BUY_POKEMON_PATH)
    public ResponseEntity<PlayerPokemonDTO> buyPokemon(@RequestBody @Validated PlayerPokemonBuyDTO playerPokemonBuyDTO) throws NotEnoughMoneyException, NotFoundException, UnavailableItemException {
        log.info("Controller POST " + SHOP_BUY_POKEMON_PATH + " got request for "
                + playerPokemonBuyDTO.getPlayerId()
                + " to buy " + playerPokemonBuyDTO.getPokemonId());
        PlayerPokemonDTO newPlayerPokemon = shopService.buyPokemon(playerPokemonBuyDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(newPlayerPokemon);
    }

    /**
     * Handles request to return list of all available pokemons to buy.
     */
    @GetMapping(SHOP_BUY_POKEMON_PATH)
    public List<PokemonDTO> getAllPokemons() {
        log.info("Controller GET " + SHOP_BUY_POKEMON_PATH + " got request");
        List<PokemonDTO> pokemons = shopService.getAllPokemons();
        return pokemons;
    }

}
