package ru.kovalenko.pokemon_fight.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.bootstrap.StoryDataProcess;
import ru.kovalenko.pokemon_fight.bootstrap.validator.LevelValidator;
import ru.kovalenko.pokemon_fight.bootstrap.validator.StoryValidator;

@Component
@RequiredArgsConstructor
public class StoryUtil {

    private final StoryDataProcess storyDataProcess;

    public String getViewStoryName(String storyName, Integer version) {
        return storyDataProcess.getStoryPropertiesList().stream()
                .filter(story -> story.getProperty(StoryDataProcess.STORY_FILENAME_PROPERTY).equals(storyName) &&
                        Integer.parseInt(story.getProperty(StoryValidator.STORY_VERSION_PROPERTY, "1")) == version)
                .map(story -> story.getProperty(StoryValidator.STORY_NAME_PROPERTY))
                .findFirst()
                .orElseThrow();
    }
}
