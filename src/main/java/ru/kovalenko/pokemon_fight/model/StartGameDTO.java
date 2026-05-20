package ru.kovalenko.pokemon_fight.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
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
    @Positive
    @Max(4)
    private Integer size;

    @NotNull
    private GameType gameType;
}
