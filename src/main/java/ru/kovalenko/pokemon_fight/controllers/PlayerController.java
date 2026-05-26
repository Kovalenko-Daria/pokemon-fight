package ru.kovalenko.pokemon_fight.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import ru.kovalenko.pokemon_fight.exceptions.InvalidDataException;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableItemException;
import ru.kovalenko.pokemon_fight.model.*;
import ru.kovalenko.pokemon_fight.services.PlayerService;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/**
 * REST controller for creating, logining and returning back info about player.
 *
 * @author da.d.kovalenko
 * @see RestController
 * @see PlayerService
 */

@Slf4j
@RequiredArgsConstructor
@RestController
public class PlayerController {

    /**
     * Path for entering account.
     */
    public static final String PLAYER_ENTRY_PATH = "/api/v1/player/enter";
    /**
     * Path for receiving info about player.
     */
    public static final String PLAYER_ID_PATH = "/api/v1/player/{playerId}";
    /**
     * Path for registering new account.
     */
    public static final String PLAYER_REGISTER_PATH = "/api/v1/player/register";
    /**
     * Path for getting list of player pokemons.
     */
    public static final String PLAYER_ID_POKEMON_PATH = "/api/v1/player/{playerId}/pokemon";
    /**
     * Path for changing pokemon name.
     */
    public static final String PLAYER_POKEMON_PATH = "/api/v1/player/pokemon";
    /**
     * Path for getting list of player skills.
     */
    public static final String PLAYER_ID_SKILL_PATH = "/api/v1/player/{playerId}/skill";
    /**
     * Path for getting top of players.
     */
    public static final String PLAYER_TOP_PATH = "/api/v1/player/top";
    /**
     * Path for getting list of player games.
     */
    public static final String PLAYER_CURRENT_GAME_PATH = "/api/v1/player/{playerId}/game";

    /**
     * Path for getting list of player stories.
     */
    public static final String PLAYER_CURRENT_STORY_PATH = "/api/v1/player/{playerId}/story";

    /**
     * Service with player business logic.
     */
    private final PlayerService playerService;

    /**
     * Handles request to enter account.
     *
     * @param playerDTO necessary data for entering account
     */
    @PostMapping(PLAYER_ENTRY_PATH)
    public PlayerDTO postPlayerEnter(@Validated @RequestBody PlayerDTO playerDTO) throws NotFoundException {
        log.info("POST " + PLAYER_ENTRY_PATH + " got request for " + playerDTO.getNickname());
        return playerService.getPlayerByNickname(playerDTO).orElseThrow(NotFoundException::new);
    }

    /**
     * Handles request to return info about player.
     *
     * @param playerId indentifier of the player
     */
    @GetMapping(PLAYER_ID_PATH)
    public PlayerDTO getPlayerById(@PathVariable UUID playerId) throws NotFoundException {
        log.info("GET " + PLAYER_ID_PATH + " got request for " + playerId);
        return playerService.getPlayerById(playerId).orElseThrow(NotFoundException::new);
    }

    /**
     * Handles request to register new player.
     *
     * @param playerDTO necessary data for creating account
     */
    @PostMapping(PLAYER_REGISTER_PATH)
    public ResponseEntity<PlayerDTO> postPlayer(@Validated @RequestBody PlayerDTO playerDTO) throws InvalidDataException, NotFoundException, UnavailableItemException {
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

    /**
     * Handles request to return list of player pokemons.
     *
     * @param playerId indentifier of the player
     */
    @GetMapping(PLAYER_ID_POKEMON_PATH)
    public List<PlayerPokemonDTO> getPlayerPokemonList(@PathVariable UUID playerId) throws NotFoundException {
        log.info("GET " + PLAYER_ID_POKEMON_PATH + " got request for " + playerId);
        return playerService.getPlayerPokemons(playerId);
    }

    /**
     * Handles request to change player pokemon name.
     *
     * @param playerPokemonDTO data about player pokemon
     */
    @PatchMapping(PLAYER_POKEMON_PATH)
    public List<PlayerPokemonDTO> postPlayerPokemonName(@Validated @RequestBody PlayerPokemonDTO playerPokemonDTO) throws NotFoundException {
        log.info("POST " + PLAYER_POKEMON_PATH + " got request for " + playerPokemonDTO.getId());
        return playerService.changePlayerPokemon(playerPokemonDTO);
    }

    /**
     * Handles request to return list of player skills.
     *
     * @param playerId indentifier of the player
     */
    @GetMapping(PLAYER_ID_SKILL_PATH)
    public List<PlayerSkillDTO> getPlayerSkillList(@PathVariable UUID playerId) throws NotFoundException {
        log.info("GET " + PLAYER_ID_SKILL_PATH + " got request for " + playerId);
        return playerService.getPlayerSkills(playerId);
    }

    /**
     * Handles request to return list of top players.
     *
     * @param limit  amount of players in the list
     * @param offset amount of the players which are skipped
     */
    @GetMapping(PLAYER_TOP_PATH)
    public List<PlayerTopDTO> getPlayerTopList(@RequestParam(required = false) Integer limit,
                                               @RequestParam(required = false) Integer offset) {
        log.info("GET " + PLAYER_TOP_PATH + " got request");
        return playerService.getPlayerTop(limit, offset);
    }

    /**
     * Handles request to return list of player games.
     *
     * @param playerId indentifier of the player
     */
    @GetMapping(PLAYER_CURRENT_GAME_PATH)
    public List<GameDTO> getPlayerCurrentGames(@PathVariable UUID playerId) throws NotFoundException {
        log.info("GET " + PLAYER_CURRENT_GAME_PATH + " got request for " + playerId);
        return playerService.getPlayerCurrentGames(playerId);
    }

    /**
     * Handles request to return list of player stories.
     *
     * @param playerId indentifier of the player
     */
    @GetMapping(PLAYER_CURRENT_STORY_PATH)
    public List<StoryProgressDTO> getPlayerCurrentStories(@PathVariable UUID playerId) throws NotFoundException {
        log.info("GET " + PLAYER_CURRENT_STORY_PATH + " got request for " + playerId);
        return playerService.getPlayerCurrentStories(playerId);
    }

}
