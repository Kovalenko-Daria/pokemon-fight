package ru.kovalenko.pokemon_fight.events;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class StoryLevelProgressEvent {
    private UUID gameStoryLevelProgressId;
    private String sessionId;
}
