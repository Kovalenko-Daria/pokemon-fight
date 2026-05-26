package ru.kovalenko.pokemon_fight.events;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class GameJoinEvent {
    private UUID gameId;
    private String sessionId;
}
