package ru.kovalenko.pokemon_fight.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.model.*;
import ru.kovalenko.pokemon_fight.services.PlayerService;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
@RestController
public class PlayerController {

    public static final String PLAYER_ENTRY_PATH = "/api/v1/player/enter";
    public static final String PLAYER_ID_PATH = "/api/v1/player/{playerId}";
    public static final String PLAYER_REGISTER_PATH = "/api/v1/player/register";
    public static final String PLAYER_ID_POKEMON_PATH = "/api/v1/player/{playerId}/pokemon";
    public static final String PLAYER_POKEMON_ID_PATH = "/api/v1/player/pokemon";
    public static final String PLAYER_ID_SKILL_PATH = "/api/v1/player/{playerId}/skill";
    public static final String PLAYER_TOP_PATH = "/api/v1/player/top";
    public static final String PLAYER_CURRENT_GAME_PATH = "/api/v1/player/{playerId}/game";


    private final PlayerService playerService;

    @PostMapping(PLAYER_ENTRY_PATH)
    public PlayerDTO postPlayerEnter(@Validated @RequestBody PlayerDTO playerDTO) {
        log.info("POST " + PLAYER_ENTRY_PATH + " got request for " + playerDTO.getNickname());
        return playerService.getPlayerByNickname(playerDTO).orElseThrow(NotFoundException::new);
    }

    @GetMapping(PLAYER_ID_PATH)
    public PlayerDTO getPlayerById(@PathVariable UUID playerId) {
        log.info("GET " + PLAYER_ID_PATH + " got request for " + playerId);
        return playerService.getPlayerById(playerId).orElseThrow(NotFoundException::new);
    }

    @PostMapping(PLAYER_REGISTER_PATH)
    public ResponseEntity<PlayerDTO> postPlayer(@Validated @RequestBody PlayerDTO playerDTO) {
        log.info("POST " + PLAYER_REGISTER_PATH + " got request for " + playerDTO.getNickname());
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
        log.info("GET " + PLAYER_ID_POKEMON_PATH + " got request for " + playerId);
        return playerService.getPlayerPokemons(playerId);
    }

    @PatchMapping(PLAYER_POKEMON_ID_PATH)
    public List<PlayerPokemonDTO> postPlayerPokemonName(@Validated @RequestBody PlayerPokemonDTO playerPokemonDTO) {
        log.info("POST " + PLAYER_POKEMON_ID_PATH + " got request for " + playerPokemonDTO.getId());
        return playerService.changePlayerPokemon(playerPokemonDTO);
    }

    @GetMapping(PLAYER_ID_SKILL_PATH)
    public List<PlayerSkillDTO> getPlayerSkillList(@PathVariable UUID playerId) {
        log.info("GET " + PLAYER_ID_SKILL_PATH + " got request for " + playerId);
        return playerService.getPlayerSkills(playerId);
    }

    @GetMapping(PLAYER_TOP_PATH)
    public List<PlayerTopDTO> getPlayerTopList(@RequestParam(required = false) Integer limit,
                                               @RequestParam(required = false) Integer offset) {
        log.info("GET " + PLAYER_TOP_PATH + " got request");
        return playerService.getPlayerTop(limit, offset);
    }

    @GetMapping(PLAYER_CURRENT_GAME_PATH)
    public List<GameDTO> getPlayerCurrentGames(@PathVariable UUID playerId) {
        log.info("GET " + PLAYER_CURRENT_GAME_PATH + " got request for " + playerId);
        return playerService.getPlayerCurrentGames(playerId);
    }

}
