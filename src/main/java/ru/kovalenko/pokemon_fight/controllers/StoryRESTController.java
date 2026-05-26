package ru.kovalenko.pokemon_fight.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import ru.kovalenko.pokemon_fight.configs.WebSocketConfig;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableItemException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableStoryException;
import ru.kovalenko.pokemon_fight.model.*;
import ru.kovalenko.pokemon_fight.services.StoryService;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Slf4j
public class StoryRESTController {
    public static final String START_STORY_PATH = "/api/v1/story/start";
    public static final String STORY_POKEMON_PATH = "/api/v1/story/pokemon";
    public static final String STORY_PATH = "/api/v1/story";
    public static final String STORY_PROGRESS_ID_PATH = "/api/v1/story/{storyProgressId}";
    public static final String START_STORY_LEVEL_PATH = "/api/v1/story/{storyProgressId}/level/start";

    private final StoryService storyService;

    @GetMapping(STORY_PATH)
    public List<StoryDTO> getAvailableStories(){
        return storyService.getAvailableStories();
    }

    @PostMapping(START_STORY_PATH)
    public ResponseEntity<StoryProgressDTO> startStory(@RequestBody @Validated StartStoryDTO startStoryDTO) throws NotFoundException {
    StoryProgressDTO storyDTO = storyService.startStory(startStoryDTO);
        log.info("StoryProgress " + storyDTO.getId() + " is created");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(storyDTO);
    }

    @PostMapping(STORY_POKEMON_PATH)
    public ResponseEntity<StoryProgressDTO> addPlayerPokemonsToStory(@RequestBody @Validated StartStoryPlayerPokemonDTO startStoryPlayerPokemonDTO) throws NotFoundException, UnavailableStoryException, UnavailableItemException {
        StoryProgressDTO storyDTO = storyService.addPlayerPokemonsToStory(startStoryPlayerPokemonDTO);
        log.info("Player pokemons added to StoryProgress " + storyDTO.getId());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping(STORY_PROGRESS_ID_PATH)
    public ResponseEntity<Void> giveUpStory(@PathVariable UUID storyProgressId) throws NotFoundException {
        storyService.giveUpStory(storyProgressId);
        log.info("StoryProgress " + storyProgressId + " is lost");
        return ResponseEntity.noContent()
                .build();
    }

    @PostMapping(START_STORY_LEVEL_PATH)
    public ResponseEntity<Void> startNextStoryLevel(@PathVariable UUID storyProgressId) throws NotFoundException, UnavailableStoryException {
        StoryLevelProgressDTO storyLevelProgressDTO = storyService.startNextStoryLevel(storyProgressId);
        log.info("StoryLevelProgress " + storyLevelProgressDTO.getStoryLevelProgressId() + " is created");
        URI location = ServletUriComponentsBuilder
                .fromCurrentServletMapping()
                .port(8080)
                .path(WebSocketConfig.PLAYER_PREFIX + StoryWSController.JOIN_STORY_LEVEL_PATH.replace("{storyLevelProgressId}", storyLevelProgressDTO.getStoryLevelProgressId().toString()))
                .build()
                .toUri();
        return ResponseEntity.created(location)
                .build();
    }

}
