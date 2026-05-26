package ru.kovalenko.pokemon_fight.model;

import lombok.Data;

import java.util.UUID;

@Data
public class StartStoryDTO {
    private UUID playerId;
    private UUID storyId;
}
