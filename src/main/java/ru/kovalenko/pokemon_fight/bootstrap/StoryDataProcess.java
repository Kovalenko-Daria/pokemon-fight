package ru.kovalenko.pokemon_fight.bootstrap;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.bootstrap.loader.LevelLoader;
import ru.kovalenko.pokemon_fight.bootstrap.loader.StoryLoader;
import ru.kovalenko.pokemon_fight.bootstrap.validator.LevelValidator;
import ru.kovalenko.pokemon_fight.bootstrap.validator.StoryValidator;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Scans files with story and level data, validates them and loads them into the database
 * Also gives access to the file properties during running the application
 *
 * @see LevelValidator
 * @see LevelLoader
 * @see StoryValidator
 * @see StoryLoader
 * @author da.d.kovalenko
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StoryDataProcess implements CommandLineRunner {

    public final static String STORY_PATH = "classpath:static/game.plots/stories/*.properties";
    public final static String LEVEL_PATH = "classpath:static/game.plots/levels/*.properties";
    public final static String LOCATION_PATH = "classpath:static/game.plots/locations/*.png";

    public final static String STORY_FILENAME_PROPERTY = "story.filename";
    public final static String LEVEL_FILENAME_PROPERTY = "level.filename";

    private final ResourcePatternResolver resourceResolver;

    private final LevelValidator levelValidator;
    private final StoryValidator storyValidator;

    private final LevelLoader levelLoader;
    private final StoryLoader storyLoader;

    private List<Properties> storyPropertiesList;
    private List<Properties> levelPropertiesList;


    @PostConstruct
    public void init() {
        try {
            Resource[] levelResources = resourceResolver.getResources(LEVEL_PATH);
            Resource[] storyResources = resourceResolver.getResources(STORY_PATH);

            levelPropertiesList = Arrays.stream(levelResources)
                    .map(resource -> {Properties props = new Properties();
                        try (InputStream is = resource.getInputStream();
                             Reader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
                            props.load(reader);
                            props.put(LEVEL_FILENAME_PROPERTY, resource.getFilename().replace(".properties", ""));
                        } catch (IOException e) {
                            throw new RuntimeException("Error while loading level properties: " + resource.getFilename(), e);
                        }
                        return props;
                    })
                    .toList();

            storyPropertiesList = Arrays.stream(storyResources)
                    .map(resource -> {Properties props = new Properties();
                        try (InputStream is = resource.getInputStream();
                             Reader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
                            props.load(reader);
                            props.put(STORY_FILENAME_PROPERTY, resource.getFilename().replace(".properties", "").split("__")[0]);
                        } catch (IOException e) {
                            throw new RuntimeException("Error while loading story properties: " + resource.getFilename(), e);
                        }
                        return props;
                    })
                    .toList();
        }
        catch (Exception e) {
            throw new RuntimeException("StoryDataProcess wasn't initialized", e);
        }
    }

    /**
     * Gives access to the stories' properties during running the application
     *
     * @return list of stories' properties
     * @see Properties
     */
    public List<Properties> getStoryPropertiesList() {
        return new ArrayList<>(storyPropertiesList);
    }

    /**
     * Gives access to the levels' properties during running the application
     *
     * @return list of levels' properties
     * @see Properties
     */
    public List<Properties> getLevelPropertiesList() {
        return new ArrayList<>(levelPropertiesList);
    }

    /**
     * Scans files with story and level data, validates them and loads them into the database
     *
     * @see LevelValidator
     * @see LevelLoader
     * @see StoryValidator
     * @see StoryLoader
     */
    @Override
    public void run(String... args) throws Exception {
        Set<String> levelNames = levelPropertiesList.stream()
                .map(elem -> elem.getProperty(LEVEL_FILENAME_PROPERTY))
                .collect(Collectors.toSet());
        Set<String> locationNames = Arrays.stream(resourceResolver.getResources(LOCATION_PATH))
                .map(elem -> elem.getFilename())
                .collect(Collectors.toSet());
        for (Properties level : levelPropertiesList) {
            levelValidator.validateLevel(level, locationNames);
            levelLoader.manageLevelExistence(level);
        }
        for (Properties story : storyPropertiesList) {
            storyValidator.validateStory(story, levelNames);
            storyLoader.manageStoryExistence(story);
        }

    }
}
