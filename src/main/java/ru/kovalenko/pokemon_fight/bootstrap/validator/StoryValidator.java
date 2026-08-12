package ru.kovalenko.pokemon_fight.bootstrap.validator;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.bootstrap.StoryDataProcess;
import ru.kovalenko.pokemon_fight.exceptions.InvalidStoryPropertyFile;

import java.io.IOException;
import java.util.*;

/**
 * Validates story properties file
 *
 * @see StoryDataProcess
 * @author da.d.kovalenko
 */
@Slf4j
@Component
public class StoryValidator {

    public final static String STORY_NAME_PROPERTY = "story.name";
    public final static String STORY_DESCRIPTION_PROPERTY = "story.description";
    public final static String STORY_START_PROPERTY = "story.start";
    public final static String STORY_FINISH_PROPERTY = "story.finish";
    public final static String STORY_LEVELS_PROPERTY = "story.levels";
    public final static String STORY_VERSION_PROPERTY = "story.version";
    public final static String STORY_AVAILABILITY_PROPERTY = "story.availability";

    private final static Set<String> levelKeys = Set.of(STORY_NAME_PROPERTY, STORY_DESCRIPTION_PROPERTY, STORY_START_PROPERTY, STORY_FINISH_PROPERTY,
             STORY_LEVELS_PROPERTY, STORY_AVAILABILITY_PROPERTY);

    Set<String> available = new HashSet<>();

    /**
     * Validates story properties file by checking if it contains all required keys and if there is only one available version of the story and there are existing levels
     * If story is invalid, then throws {@link InvalidStoryPropertyFile}
     *
     * @param storyProps story properties file
     * @param levelNames set of valid level names
     * @return true if story is valid
     * @see InvalidStoryPropertyFile
     */
    public boolean validateStory(Properties storyProps, Set<String> levelNames) throws IOException {
        for (String key : levelKeys) {
            if (!storyProps.containsKey(key)) {
                throw new InvalidStoryPropertyFile("File doesn't contain key " + key);
            }
        }
        validateAvailability(storyProps);
        validateLevels(storyProps, levelNames);
        log.info("Story " + storyProps.getProperty(StoryDataProcess.STORY_FILENAME_PROPERTY) + " is valid");
        return true;
    }

    /**
     * Validates there is only one available version of the story
     * If there is more than one available version of story, then throws {@link InvalidStoryPropertyFile}
     *
     * @param storyProps story properties file
     * @return true if story is valid
     * @see InvalidStoryPropertyFile
     */
    private boolean validateAvailability(Properties storyProps) {
        Boolean availability = Boolean.parseBoolean(storyProps.getProperty(STORY_AVAILABILITY_PROPERTY, "false"));
        if (availability) {
            if (available.contains(storyProps.getProperty(StoryDataProcess.STORY_FILENAME_PROPERTY))) {
                throw new InvalidStoryPropertyFile("There are more than 1 available versions of story " + storyProps.getProperty(StoryDataProcess.STORY_FILENAME_PROPERTY));
            }
            available.add(storyProps.getProperty(StoryDataProcess.STORY_FILENAME_PROPERTY));
        }
        return true;
    }

    /**
     * Validates story properties file by checking if all levels are existing
     * If some levels doesn't exist, then throws {@link InvalidStoryPropertyFile}
     *
     * @param storyProps story properties file
     * @param levelNames set of valid level names
     * @return true if all levels exist
     * @see InvalidStoryPropertyFile
     */
    private boolean validateLevels(Properties storyProps, Set<String> levelNames) {
        String[] levels = storyProps.getProperty(STORY_LEVELS_PROPERTY).split(",");
        for (String level : levels) {
            if (!levelNames.contains(level)) {
                throw new InvalidStoryPropertyFile("File contains invalid level " + level);
            }
        }
        log.info("Levels in story are valid");
        return true;
    }
}
