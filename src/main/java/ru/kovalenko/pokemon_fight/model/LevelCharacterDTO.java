package ru.kovalenko.pokemon_fight.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LevelCharacterDTO {
    private PlayerPokemonDTO playerPokemon;
    private String startPhrase;
    private String finishWinPhrase;
    private String finishFailPhrase;
}
