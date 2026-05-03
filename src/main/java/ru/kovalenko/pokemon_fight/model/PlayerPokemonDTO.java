package ru.kovalenko.pokemon_fight.model;

import lombok.*;

import java.util.UUID;

@Data
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlayerPokemonDTO {
    private UUID id;

    private String name;

    private Integer winAmt;

    private PokemonType pokemonType;

    private Integer pokemonLevel;

    private UUID transactionId;

    private String imageName;
}
