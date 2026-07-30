package ru.kovalenko.pokemon_fight.bootstrap.validator;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.exceptions.InvalidStoryPropertyFile;

import java.io.IOException;
import java.util.*;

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

    public boolean validateStory(Resource story, Set<String> levelNames) throws IOException {
        Properties storyProps = new Properties();
        storyProps.load(story.getInputStream());
        String storyName = story.getFilename().replace(".property", "");
        log.info("Validation of story " + story.getFilename() + " has started");
        for (String key : levelKeys) {
            if (!storyProps.containsKey(key)) {
                throw new InvalidStoryPropertyFile("File doesn't contain key " + key);
            }
        }
        validateAvailability(storyProps, storyName);
        validateLevels(storyProps, levelNames);
        log.info("Story " + story.getFilename() + " is valid");
        return true;
    }

    private boolean validateAvailability(Properties storyProps, String storyName) {
        Boolean availability = Boolean.parseBoolean(storyProps.getProperty(STORY_AVAILABILITY_PROPERTY, "false"));
        if (availability) {
            if (available.contains(storyName)) {
                throw new InvalidStoryPropertyFile("There are more than 1 available versions of stiry " + storyName);
            }
            available.add(storyName);
        }
        return true;
    }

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
