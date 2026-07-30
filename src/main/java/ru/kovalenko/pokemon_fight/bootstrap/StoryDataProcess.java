package ru.kovalenko.pokemon_fight.bootstrap;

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

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class StoryDataProcess implements CommandLineRunner {

    public final static String STORY_PATH = "classpath:game.plots/stories/*.properties";
    public final static String LEVEL_PATH = "classpath:game.plots/levels/*.properties";
    public final static String LOCATION_PATH = "classpath:game.plots/locations/*.png";

    private final ResourcePatternResolver resourceResolver;

    private final LevelValidator levelValidator;
    private final StoryValidator storyValidator;

    private final LevelLoader levelLoader;
    private final StoryLoader storyLoader;



    @Override
    public void run(String... args) throws Exception {
        Resource[] levelResources = resourceResolver.getResources(LEVEL_PATH);
        Resource[] storyResources = resourceResolver.getResources(STORY_PATH);
        Set<String> levelNames = Arrays.stream(levelResources)
                .map(elem -> elem.getFilename().replace(".properties", ""))
                .collect(Collectors.toSet());
        Set<String> locationNames = Arrays.stream(resourceResolver.getResources(LOCATION_PATH))
                .map(elem -> elem.getFilename())
                .collect(Collectors.toSet());
        for (Resource level : levelResources) {
            levelValidator.validateLevel(level, locationNames);
            levelLoader.manageLevelExistence(level);
        }
        for (Resource story : storyResources) {
            storyValidator.validateStory(story, levelNames);
            storyLoader.manageStoryExistence(story);
        }
    }
}
