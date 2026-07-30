package ru.kovalenko.pokemon_fight.bootstrap.loader;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.bootstrap.validator.LevelValidator;
import ru.kovalenko.pokemon_fight.entities.Player;
import ru.kovalenko.pokemon_fight.entities.PlayerPokemon;
import ru.kovalenko.pokemon_fight.entities.Pokemon;
import ru.kovalenko.pokemon_fight.entities.StoryLevel;
import ru.kovalenko.pokemon_fight.exceptions.InvalidStoryPropertyFile;
import ru.kovalenko.pokemon_fight.model.PokemonType;
import ru.kovalenko.pokemon_fight.repositories.*;
import ru.kovalenko.pokemon_fight.services.GameService;
import ru.kovalenko.pokemon_fight.services.ShopService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class LevelLoader {

    private final StoryLevelRepository storyLevelRepository;
    private final PokemonRepository pokemonRepository;
    private final PokemonLevelRepository pokemonLevelRepository;
    private final PlayerRepository playerRepository;
    private final PlayerPokemonRepository playerPokemonRepository;

    public void manageLevelExistence(Resource level) throws IOException {
        String levelName = level.getFilename().replace(".properties", "");
        String levelHashSum = String.valueOf(level.getContentAsString(StandardCharsets.UTF_8).hashCode());

        Optional<StoryLevel> existLevel = storyLevelRepository.findFirstByStoryLevelName(levelName);
        if (existLevel.isPresent()) {
            if (!existLevel.get().getHashSum().equals(levelHashSum)) {
                throw new InvalidStoryPropertyFile("File " + level.getFilename() + " was modified");
            }
            log.info("Level " + levelName  + " already loaded to db");
        }

        else {
            StoryLevel newStoryLevel = StoryLevel.builder()
                    .storyLevelName(levelName)
                    .hashSum(levelHashSum)
                    .storyPokemonList(createLevelCharacters(level))
                    .build();
            storyLevelRepository.save(newStoryLevel);
            log.info("Level " + levelName  + " was loaded to db");
        }

    }

    private List<UUID> createLevelCharacters(Resource level) throws IOException {
        Properties levelProps = new Properties();
        levelProps.load(level.getInputStream());
        String[] characters = levelProps.getProperty(LevelValidator.LEVEL_CHARACTER_PROPERTY).split(",");
        List<UUID> createdCharacters = new ArrayList<>();
        for (String character : characters) {
            String propName = levelProps.getProperty("level." + character + "." + LevelValidator.LEVEL_CHARACTER_NAME_PROPERTY, "");
            String propType = levelProps.getProperty("level." + character + "." + LevelValidator.LEVEL_CHARACTER_TYPE_PROPERTY, "");
            createdCharacters.add(createLevelCharacter(propName, propType));
        }
        return createdCharacters;
    }

    private UUID createLevelCharacter(String propName, String propType) {
        PokemonType pokemonType = PokemonType.valueOf(propType);
        Pokemon pokemon = pokemonRepository.findByPokemonType(pokemonType);
        Player computer = playerRepository.findByNickname(GameService.COMPUTER_NICKNAME);
        PlayerPokemon playerPokemon = PlayerPokemon.builder()
                .name(propName)
                .player(computer)
                .pokemon(pokemon)
                .pokemonLevel(pokemonLevelRepository.findByNumber(ShopService.START_POKEMON_LEVEL))
                .winAmt(0)
                .storyFlg(true)
                .build();
        return playerPokemonRepository.save(playerPokemon).getId();
    }
}
