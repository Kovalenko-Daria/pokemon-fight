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
        return getStoryProperty(storyName, version, StoryValidator.STORY_NAME_PROPERTY);
    }

    public String getStoryDescription(String storyName, Integer version) {
        return getStoryProperty(storyName, version, StoryValidator.STORY_DESCRIPTION_PROPERTY);
    }

    public String getStoryStart(String storyName, Integer version) {
        return getStoryProperty(storyName, version, StoryValidator.STORY_START_PROPERTY);
    }

    public String getStoryFinish(String storyName, Integer version) {
        return getStoryProperty(storyName, version, StoryValidator.STORY_FINISH_PROPERTY);
    }

    private String getStoryProperty(String storyName, Integer version, String property) {
        return storyDataProcess.getStoryPropertiesList().stream()
                .filter(story -> story.getProperty(StoryDataProcess.STORY_FILENAME_PROPERTY).equals(storyName) &&
                        Integer.parseInt(story.getProperty(StoryValidator.STORY_VERSION_PROPERTY, "1")) == version)
                .map(story -> story.getProperty(property))
                .findFirst()
                .orElseThrow();
    }
}
