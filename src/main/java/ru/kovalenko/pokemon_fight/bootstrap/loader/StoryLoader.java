package ru.kovalenko.pokemon_fight.bootstrap.loader;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.bootstrap.StoryDataProcess;
import ru.kovalenko.pokemon_fight.bootstrap.validator.LevelValidator;
import ru.kovalenko.pokemon_fight.bootstrap.validator.StoryValidator;
import ru.kovalenko.pokemon_fight.entities.*;
import ru.kovalenko.pokemon_fight.exceptions.InvalidStoryPropertyFile;
import ru.kovalenko.pokemon_fight.model.PokemonType;
import ru.kovalenko.pokemon_fight.repositories.*;
import ru.kovalenko.pokemon_fight.services.GameService;
import ru.kovalenko.pokemon_fight.services.ShopService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Loads story from properties files to database
 *
 * @see StoryDataProcess
 * @author da.d.kovalenko
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StoryLoader {

    private final StoryLevelRepository levelRepository;
    private final StoryRepository storyRepository;

    /**
     * Checks if story is already loaded to database
     * If story exists in database, then its hashsum is being checked. If hashsum is equal or story availability has changed then story is ignored but if not, {@link InvalidStoryPropertyFile} is thrown
     * If story does not exist in database, then it is being loaded
     * All story's levels must be loaded before story
     *
     * @param storyProps properties file with story data
     * @see InvalidStoryPropertyFile
     */
    public void manageStoryExistence(Properties storyProps) throws IOException {
        String storyName = storyProps.getProperty(StoryDataProcess.STORY_FILENAME_PROPERTY);
        Integer storyVersion = Integer.parseInt(storyProps.getProperty(StoryValidator.STORY_VERSION_PROPERTY, "1"));
        Boolean storyAvailability = Boolean.parseBoolean(storyProps.getProperty(StoryValidator.STORY_VERSION_PROPERTY, "true"));
        String storyHashSum = String.valueOf(storyProps.hashCode());
        List<String> levelNames = Arrays.stream(storyProps.getProperty(StoryValidator.STORY_LEVELS_PROPERTY).split(",")).toList();

        Optional<Story> existStory = storyRepository.findFirstByStoryNameAndVersion(storyName, storyVersion);
        if (existStory.isPresent()) {
            if (!existStory.get().getAvailability().equals(storyAvailability)) {
                existStory.get().setAvailability(storyAvailability);
                existStory.get().setHashSum(storyHashSum);
                storyRepository.save(existStory.get());
                log.info("Story " + storyName  + " was updated in db");
            }
            else if (!existStory.get().getHashSum().equals(storyHashSum)) {
                throw new InvalidStoryPropertyFile("File " + storyName + " version " + storyVersion + " was modified");
            }
            else {
                log.info("Story " + storyName  + " already loaded to db");
            }
        }

        else {
            Story newStory = Story.builder()
                    .storyName(storyName)
                    .version(storyVersion)
                    .availability(storyAvailability)
                    .hashSum(storyHashSum)
                    .storyLevelList(getLevels(levelNames))
                    .build();
            storyRepository.save(newStory);
            log.info("Story " + storyName  + " version" + storyVersion + " was loaded to db");
        }

    }

    /**
     * Finds and returns all story level id's
     *
     * @param levelNames list of level names
     * @return list of levels' ids
     */
    private List<UUID> getLevels(List<String> levelNames) {
        List<UUID> levelsUUID = new ArrayList<>();
        for (String levelName : levelNames) {
            levelsUUID.add(levelRepository.findFirstByStoryLevelName(levelName).get().getId());
        }
        return levelsUUID;
    }
}
