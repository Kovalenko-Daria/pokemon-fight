package ru.kovalenko.pokemon_fight.bootstrap.validator;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.bootstrap.StoryDataProcess;
import ru.kovalenko.pokemon_fight.exceptions.InvalidStoryPropertyFile;

import java.io.IOException;
import java.util.Properties;
import java.util.Set;

/**
 * Validates level properties file
 *
 * @see StoryDataProcess
 * @author da.d.kovalenko
 */
@Slf4j
@Component
public class LevelValidator {

    public final static String LEVEL_NAME_PROPERTY = "level.name";
    public final static String LEVEL_LOCATION_PROPERTY = "level.location";
    public final static String LEVEL_COIN_PROPERTY = "level.coin";
    public final static String LEVEL_SCORE_PROPERTY = "level.score";
    public final static String LEVEL_CHARACTER_PROPERTY = "level.characters";

    public final static String LEVEL_CHARACTER_NAME_PROPERTY = "name";
    public final static String LEVEL_CHARACTER_TYPE_PROPERTY = "type";
    public final static String LEVEL_CHARACTER_START_PHRASE_PROPERTY = "start.phrase";
    public final static String LEVEL_CHARACTER_FINISH_WIN_PHRASE_PROPERTY = "finish.win.phrase";
    public final static String LEVEL_CHARACTER_FINISH_FAIL_PHRASE_PROPERTY = "finish.fail.phrase";

    private final static Set<String> levelKeys = Set.of(LEVEL_NAME_PROPERTY, LEVEL_LOCATION_PROPERTY, LEVEL_CHARACTER_PROPERTY, LEVEL_COIN_PROPERTY, LEVEL_SCORE_PROPERTY);
    private final static Set<String> levelCharacterKeys = Set.of(LEVEL_CHARACTER_NAME_PROPERTY, LEVEL_CHARACTER_TYPE_PROPERTY,LEVEL_CHARACTER_START_PHRASE_PROPERTY, LEVEL_CHARACTER_FINISH_WIN_PHRASE_PROPERTY, LEVEL_CHARACTER_FINISH_FAIL_PHRASE_PROPERTY);

    /**
     * Validates level properties file by checking if it contains all required keys, if location is valid and if all characters are valid
     * If level is invalid, then throws {@link InvalidStoryPropertyFile}
     *
     * @param levelProps level properties file
     * @param locationNames set of valid location names
     * @return true if level is valid
     * @see InvalidStoryPropertyFile
     */
    public boolean validateLevel(Properties levelProps, Set<String> locationNames) {
        log.info("Validation of level " + levelProps.getProperty(StoryDataProcess.LEVEL_FILENAME_PROPERTY) + " has started");
        for (String key : levelKeys) {
            if (!levelProps.containsKey(key)) {
                throw new InvalidStoryPropertyFile("File doesn't contain key " + key);
            }
        }
        validateLocation(levelProps, locationNames);
        validateCharacters(levelProps);
        log.info("Level " + levelProps.getProperty(StoryDataProcess.LEVEL_FILENAME_PROPERTY) + " is valid");
        return true;
    }

    /**
     * Validates level properties file contains valid location
     * If level location is invalid, then throws {@link InvalidStoryPropertyFile}
     *
     * @param levelProps level properties file
     * @param locationNames set of valid location names
     * @return true if level location is valid
     * @see InvalidStoryPropertyFile
     */
    private boolean validateLocation(Properties levelProps, Set<String> locationNames) {
        String location = levelProps.getProperty(LEVEL_LOCATION_PROPERTY);
        if (!locationNames.contains(location)) {
            throw new InvalidStoryPropertyFile("File " + levelProps.getProperty(StoryDataProcess.LEVEL_FILENAME_PROPERTY) + " contains invalid location");
        }
        log.info("Location " + location + " is valid");
        return true;
    }

    /**
     * Calls validation function for each level character
     * If level characters are invalid, then throws {@link InvalidStoryPropertyFile}
     *
     * @param levelProps level properties file
     * @return true if level characters are valid
     * @see InvalidStoryPropertyFile
     */
    private boolean validateCharacters(Properties levelProps) {
        String[] characters = levelProps.getProperty(LEVEL_CHARACTER_PROPERTY).split(",");
        for (String character : characters) {
            validateCharacter(levelProps, character);
        }
        log.info("Level characters in level " + levelProps.getProperty(StoryDataProcess.LEVEL_FILENAME_PROPERTY) + " are valid");
        return true;
    }

    /**
     * Validates level properties file contains valid character
     * If level character is invalid, then throws {@link InvalidStoryPropertyFile}
     *
     * @param levelProps level properties file
     * @param character character which is checked
     * @return true if level character is valid
     * @see InvalidStoryPropertyFile
     */
    private boolean validateCharacter(Properties levelProps, String character) {
        String finalKey;
        for (String key : levelCharacterKeys) {
            finalKey = "level." + character + "." + key;
            if (!levelProps.containsKey(finalKey)) {
                throw new InvalidStoryPropertyFile("File " + levelProps.getProperty(StoryDataProcess.LEVEL_FILENAME_PROPERTY) + " doesn't contain key " + finalKey);
            }
        }
        log.info("Character " + character + " is valid");
        return true;
    }
}
