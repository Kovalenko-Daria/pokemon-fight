package ru.kovalenko.pokemon_fight.model;

import lombok.*;

import java.util.UUID;

@Data
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class GamePokemonDTO {
    private PlayerPokemonDTO playerPokemon;

    private Integer hp;

    private Integer ultimateAmt;

    private Integer normalAmt;
}
