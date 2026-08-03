package ru.kovalenko.pokemon_fight.bootstrap.validator;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.bootstrap.StoryDataProcess;
import ru.kovalenko.pokemon_fight.exceptions.InvalidStoryPropertyFile;

import java.io.IOException;
import java.util.Properties;
import java.util.Set;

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

    public boolean validateLevel(Properties levelProps, Set<String> locationNames) throws IOException {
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

    private boolean validateLocation(Properties levelProps, Set<String> locationNames) throws IOException {
        String location = levelProps.getProperty(LEVEL_LOCATION_PROPERTY);
        if (!locationNames.contains(location)) {
            throw new InvalidStoryPropertyFile("File " + levelProps.getProperty(StoryDataProcess.LEVEL_FILENAME_PROPERTY) + " contains invalid location");
        }
        log.info("Location " + location + " is valid");
        return true;
    }

    private boolean validateCharacters(Properties levelProps) throws IOException {
        String[] characters = levelProps.getProperty(LEVEL_CHARACTER_PROPERTY).split(",");
        for (String character : characters) {
            validateCharacter(levelProps, character);
        }
        log.info("Level characters in level " + levelProps.getProperty(StoryDataProcess.LEVEL_FILENAME_PROPERTY) + " are valid");
        return true;
    }

    private boolean validateCharacter(Properties levelProps, String character) throws IOException {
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
