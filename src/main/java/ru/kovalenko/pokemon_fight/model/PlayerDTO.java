package ru.kovalenko.pokemon_fight.model;

import lombok.Data;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Data
public class PlayerDTO {

    private UUID id;

    private String nickname;

    private Integer score;

    private Integer coin_amt;

    private PlayerLevelDTO playerLevelDTO;

    private Set<PlayerPokemonDTO> playerPokemonDTOs;

    private Set<GameDTO> winGameDTOs;

}
