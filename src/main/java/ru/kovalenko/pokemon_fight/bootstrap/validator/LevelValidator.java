package ru.kovalenko.pokemon_fight.bootstrap.validator;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.exceptions.InvalidStoryPropertyFile;

import java.io.IOException;
import java.util.List;
import java.util.Properties;
import java.util.Set;

@Slf4j
@Component
public class LevelValidator {

    public final static String LEVEL_LOCATION_PROPERTY = "level.location";
    public final static String LEVEL_COIN_PROPERTY = "level.coin";
    public final static String LEVEL_SCORE_PROPERTY = "level.score";
    public final static String LEVEL_CHARACTER_PROPERTY = "level.characters";

    public final static String LEVEL_CHARACTER_NAME_PROPERTY = "name";
    public final static String LEVEL_CHARACTER_TYPE_PROPERTY = "type";

    private final static Set<String> levelKeys = Set.of(LEVEL_LOCATION_PROPERTY, LEVEL_CHARACTER_PROPERTY, LEVEL_COIN_PROPERTY, LEVEL_SCORE_PROPERTY);
    private final static Set<String> levelCharacterKeys = Set.of(LEVEL_CHARACTER_NAME_PROPERTY, LEVEL_CHARACTER_TYPE_PROPERTY, "start.phrase", "finish.win.phrase", "finish.fail.phrase");

    public boolean validateLevel(Resource level, Set<String> locationNames) throws IOException {
        Properties levelProps = new Properties();
        levelProps.load(level.getInputStream());
        log.info("Validation of level " + level.getFilename() + " has started");
        for (String key : levelKeys) {
            if (!levelProps.containsKey(key)) {
                throw new InvalidStoryPropertyFile("File doesn't contain key " + key);
            }
        }
        validateLocation(levelProps, locationNames);
        validateCharacters(levelProps);
        log.info("Level " + level.getFilename() + " is valid");
        return true;
    }

    private boolean validateLocation(Properties levelProps, Set<String> locationNames) throws IOException {
        String location = levelProps.getProperty(LEVEL_LOCATION_PROPERTY);
        if (!locationNames.contains(location)) {
            throw new InvalidStoryPropertyFile("File contains invalid location");
        }
        log.info("Location " + location + " is valid");
        return true;
    }

    private boolean validateCharacters(Properties levelProps) throws IOException {
        String[] characters = levelProps.getProperty(LEVEL_CHARACTER_PROPERTY).split(",");
        for (String character : characters) {
            validateCharacter(levelProps, character);
        }
        log.info("Level characters in level are valid");
        return true;
    }

    private boolean validateCharacter(Properties levelProps, String character) throws IOException {
        String finalKey;
        for (String key : levelCharacterKeys) {
            finalKey = "level." + character + "." + key;
            if (!levelProps.containsKey(finalKey)) {
                throw new InvalidStoryPropertyFile("File doesn't contain key " + finalKey);
            }
        }
        log.info("Character " + character + " is valid");
        return true;
    }
}
