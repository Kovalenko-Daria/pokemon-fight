package ru.kovalenko.pokemon_fight.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.kovalenko.pokemon_fight.entities.Pokemon;
import ru.kovalenko.pokemon_fight.model.*;
import ru.kovalenko.pokemon_fight.services.ShopService;

import java.util.List;
import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
@RestController
public class ShopController {

    public static final String SHOP_BUY_POKEMON_PATH = "/api/v1/shop/buy/pokemon";
    public static final String SHOP_BUY_SKILL_PATH = "/api/v1/shop/buy/skill";
    public static final String SHOP_RETURN_SKILL_ID_PATH = "/api/v1/shop/return/skill/{playerSkillId}";

    private final ShopService shopService;

    @PostMapping(SHOP_BUY_SKILL_PATH)
    public ResponseEntity<PlayerSkillDTO> buySkill(@RequestBody @Validated PlayerSkillBuyDTO playerSkillBuyDTO) {
        log.info("Controller POST " + SHOP_BUY_SKILL_PATH + " got request for "
                + playerSkillBuyDTO.getPlayerId()
                + " to buy " + playerSkillBuyDTO.getSkillId());
        PlayerSkillDTO newPlayerSkill = shopService.buySkill(playerSkillBuyDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(newPlayerSkill);
    }

    @GetMapping(SHOP_BUY_SKILL_PATH)
    public List<SkillDTO> getAllSkills() {
        log.info("Controller GET " + SHOP_BUY_SKILL_PATH + " got request");
        List<SkillDTO> skills = shopService.getAllSkills();
        return skills;
    }

    @PostMapping(SHOP_RETURN_SKILL_ID_PATH)
    public ResponseEntity<Void> returnSkill(@PathVariable UUID playerSkillId) {
        log.info("Controller POST " + SHOP_RETURN_SKILL_ID_PATH + " got request for " + playerSkillId);
        shopService.returnSkill(playerSkillId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(SHOP_BUY_POKEMON_PATH)
    public ResponseEntity<PlayerPokemonDTO> buyPokemon(@RequestBody @Validated PlayerPokemonBuyDTO playerPokemonBuyDTO) {
        log.info("Controller POST " + SHOP_BUY_POKEMON_PATH + " got request for "
                + playerPokemonBuyDTO.getPlayerId()
                + " to buy " + playerPokemonBuyDTO.getPokemonId());
        PlayerPokemonDTO newPlayerPokemon = shopService.buyPokemon(playerPokemonBuyDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(newPlayerPokemon);
    }

    @GetMapping(SHOP_BUY_POKEMON_PATH)
    public List<PokemonDTO> getAllPokemons() {
        log.info("Controller GET " + SHOP_BUY_POKEMON_PATH + " got request");
        List<PokemonDTO> pokemons = shopService.getAllPokemons();
        return pokemons;
    }

}
