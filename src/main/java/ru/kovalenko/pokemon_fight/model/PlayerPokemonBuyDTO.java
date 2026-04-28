package ru.kovalenko.pokemon_fight.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PlayerPokemonBuyDTO {

    @NotNull
    private UUID playerId;

    @NotNull
    private UUID pokemonId;
}
