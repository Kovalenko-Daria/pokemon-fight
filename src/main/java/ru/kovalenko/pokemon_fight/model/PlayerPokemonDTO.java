package ru.kovalenko.pokemon_fight.model;

import lombok.*;
import ru.kovalenko.pokemon_fight.entities.BuyTransaction;
import ru.kovalenko.pokemon_fight.entities.PokemonLevel;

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

    private PokemonType pokemonType;

    private Integer pokemonLevel;

    private UUID transactionId;
}
