package ru.kovalenko.pokemon_fight.model;

import lombok.*;

@Data
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StoryLevelPokemonDTO {
    private PlayerPokemonDTO playerPokemon;

    private Integer hp;

    private Integer ultimateAmt;

    private Integer normalAmt;
}
