package ru.kovalenko.pokemon_fight.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.model.PlayerDTO;
import ru.kovalenko.pokemon_fight.model.PlayerPokemonDTO;
import ru.kovalenko.pokemon_fight.services.PlayerService;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
@RestController
public class PlayerController {

    public static final String PLAYER_PATH = "/api/v1/player";

    public static final String PLAYER_ID_PATH = "/api/v1/player/{playerId}";

    public static final String PLAYER_REGISTER_PATH = "/api/v1/player/register";

    public static final String PLAYER_ID_POKEMON_PATH = "/api/v1/player/{playerId}/pokemon";

    public static final String PLAYER_ID_POKEMON_ID_PATH = "/api/v1/player/{playerId}/pokemon/{pokemonId}";

    public static final String PLAYER_POKEMON_ID_PATH = "/api/v1/player/pokemon/{pokemonId}";

    private final PlayerService playerService;

    @GetMapping(PLAYER_PATH)
    public PlayerDTO getPlayerByNickname(@Validated @RequestBody PlayerDTO playerDTO) {
        log.info("Controller GET " + PLAYER_PATH + " got request for " + playerDTO.getNickname());
        return playerService.getPlayerByNickname(playerDTO).orElseThrow(NotFoundException::new);
    }

    @GetMapping(PLAYER_ID_PATH)
    public PlayerDTO getPlayerById(@PathVariable UUID playerId) {
        log.info("Controller GET " + PLAYER_ID_PATH + " got request for " + playerId);
        return playerService.getPlayerById(playerId).orElseThrow(NotFoundException::new);
    }

    @PostMapping(PLAYER_REGISTER_PATH)
    public ResponseEntity<PlayerDTO> postPlayer(@Validated @RequestBody PlayerDTO playerDTO) {
        log.info("Controller POST " + PLAYER_REGISTER_PATH + " got request for " + playerDTO.getNickname());
        PlayerDTO newPlayer = playerService.postPlayer(playerDTO);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .port(8080)
                .path(PLAYER_ID_PATH)
                .buildAndExpand(newPlayer.getId())
                .toUri();
        return ResponseEntity.created(location)
                .body(newPlayer);
    }

    @GetMapping(PLAYER_ID_POKEMON_PATH)
    public List<PlayerPokemonDTO> getPlayerPokemonList(@PathVariable UUID playerId) {
        log.info("Controller GET " + PLAYER_ID_POKEMON_PATH + " got request for " + playerId);
        return playerService.getPlayerPokemons(playerId);
    }

    @GetMapping(PLAYER_POKEMON_ID_PATH)
    public PlayerPokemonDTO getPlayerPokemon(@PathVariable UUID pokemonId) {
        log.info("Controller GET " + PLAYER_POKEMON_ID_PATH + " got request for " + pokemonId);
        return playerService.getPlayerPokemon(pokemonId).orElseThrow(NotFoundException::new);
    }

    @PostMapping(PLAYER_ID_POKEMON_ID_PATH)
    public ResponseEntity<PlayerPokemonDTO> buyPlayerPokemon(@PathVariable UUID playerId, @PathVariable UUID pokemonId) {
        log.info("Controller POST " + PLAYER_ID_POKEMON_ID_PATH + " got request for " + playerId + " to buy " + pokemonId);
        PlayerPokemonDTO newPlayerPokemon = playerService.buyPokemon(playerId, pokemonId);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .port(8080)
                .path(PLAYER_POKEMON_ID_PATH)
                .buildAndExpand(newPlayerPokemon.getId())
                .toUri();
        return ResponseEntity.created(location)
                .body(newPlayerPokemon);
    }

}
