package ru.kovalenko.pokemon_fight.model;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GameActionDTO {

    @NotNull
    private UUID gameId;

    @NotNull
    private UUID attackGamePokemonId;

    @NotNull
    private UUID attackPlayerPokemonId;

    @NotNull
    private UUID attackSkillId;

    @NotNull
    private UUID defenseGamePokemonId;

    @NotNull
    private UUID defensePlayerPokemonId;
}
