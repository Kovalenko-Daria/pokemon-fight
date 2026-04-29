package ru.kovalenko.pokemon_fight.model;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
public class StartGameDTO {

    @NotNull
    private UUID playerPokemonId;

    @NotNull
    private GameType gameType;
}
