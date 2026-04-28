package ru.kovalenko.pokemon_fight.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ru.kovalenko.pokemon_fight.model.PlayerPokemonBuyDTO;
import ru.kovalenko.pokemon_fight.model.PlayerPokemonDTO;
import ru.kovalenko.pokemon_fight.model.PlayerSkillBuyDTO;
import ru.kovalenko.pokemon_fight.model.PlayerSkillDTO;
import ru.kovalenko.pokemon_fight.services.ShopService;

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

}
