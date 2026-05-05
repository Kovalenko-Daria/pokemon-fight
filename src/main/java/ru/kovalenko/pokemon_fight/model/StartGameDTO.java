package ru.kovalenko.pokemon_fight.model;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StartGameDTO {

    @NotNull
    private UUID playerPokemonId;

    @NotNull
    private GameType gameType;
}
