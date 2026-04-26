package ru.kovalenko.pokemon_fight.model;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Data
@Getter
@Setter
public class GamePokemonDTO {
    private UUID id;

    private GameDTO gameDTO;

    private PlayerPokemonDTO playerPokemonDTO;

    private Integer hp;
}
