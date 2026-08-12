package ru.kovalenko.pokemon_fight.bootstrap.loader;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.bootstrap.StoryDataProcess;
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
import java.util.*;

/**
 * Loads level from properties files to database
 *
 * @see StoryDataProcess
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LevelLoader {

    private final StoryLevelRepository storyLevelRepository;
    private final PokemonRepository pokemonRepository;
    private final PokemonLevelRepository pokemonLevelRepository;
    private final PlayerRepository playerRepository;
    private final PlayerPokemonRepository playerPokemonRepository;

    /**
     * Checks if level is already loaded to database
     * If level exists in database, then its hashsum is being checked. If hashsum is equal then level is ignored but if not, {@link InvalidStoryPropertyFile} is thrown
     * If level does not exist in database, then it is being loaded with all its characters to database
     *
     * @param levelProps properties file with level data
     * @see InvalidStoryPropertyFile
     * @author da.d.kovalenko
     */
    public void manageLevelExistence(Properties levelProps) {
        String levelName = levelProps.getProperty(StoryDataProcess.LEVEL_FILENAME_PROPERTY);
        String levelHashSum = String.valueOf(levelProps.hashCode());

        Optional<StoryLevel> existLevel = storyLevelRepository.findFirstByStoryLevelName(levelName);
        if (existLevel.isPresent()) {
            if (!existLevel.get().getHashSum().equals(levelHashSum)) {
                throw new InvalidStoryPropertyFile("File " + levelName + " was modified");
            }
            log.info("Level " + levelName  + " already loaded to db");
        }

        else {
            StoryLevel newStoryLevel = StoryLevel.builder()
                    .storyLevelName(levelName)
                    .hashSum(levelHashSum)
                    .storyPokemonList(createLevelCharacters(levelProps))
                    .build();
            storyLevelRepository.save(newStoryLevel);
            log.info("Level " + levelName  + " was loaded to db");
        }

    }

    /**
     * Processes level characters and calls function which creates each of them
     *
     * @param levelProps properties file with level data
     * @return list of created characters' ids
     */
    private List<UUID> createLevelCharacters(Properties levelProps) {
        String[] characters = levelProps.getProperty(LevelValidator.LEVEL_CHARACTER_PROPERTY).split(",");
        List<UUID> createdCharacters = new ArrayList<>();
        for (String character : characters) {
            String propName = levelProps.getProperty("level." + character + "." + LevelValidator.LEVEL_CHARACTER_NAME_PROPERTY, "");
            String propType = levelProps.getProperty("level." + character + "." + LevelValidator.LEVEL_CHARACTER_TYPE_PROPERTY, "");
            createdCharacters.add(createLevelCharacter(propName, propType));
        }
        return createdCharacters;
    }

    /**
     * Creates new character for level in database
     *
     * @param propName property with character name
     * @param propType property with character type
     * @return id of created character
     */
    private UUID createLevelCharacter(String propName, String propType) {
        PokemonType pokemonType = PokemonType.valueOf(propType);
        Pokemon pokemon = pokemonRepository.findByPokemonType(pokemonType);
        Player computer = playerRepository.findByNickname(GameService.COMPUTER_NICKNAME);
        Optional<PlayerPokemon> existPokemon = playerPokemonRepository.findByNameAndPlayerAndPokemonAndStoryFlg(propName, computer, pokemon, true);
        if (existPokemon.isPresent()) {
            return existPokemon.get().getId();
        }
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
