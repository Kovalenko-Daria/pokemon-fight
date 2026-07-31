package ru.kovalenko.pokemon_fight.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.bootstrap.StoryDataProcess;
import ru.kovalenko.pokemon_fight.bootstrap.validator.LevelValidator;
import ru.kovalenko.pokemon_fight.bootstrap.validator.StoryValidator;

@Component
@RequiredArgsConstructor
public class LevelUtil {

    private final StoryDataProcess storyDataProcess;

    public Integer getStoryLevelPokemonAmount(String levelName) {
        return storyDataProcess.getLevelPropertiesList().stream()
                .filter(level -> level.getProperty(StoryDataProcess.LEVEL_FILENAME_PROPERTY).equals(levelName))
                .map(level -> level.getProperty(LevelValidator.LEVEL_CHARACTER_PROPERTY).split(",").length)
                .findFirst()
                .orElseThrow();
    }
}
