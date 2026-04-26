package ru.kovalenko.pokemon_fight.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Data
@Getter
@Setter
public class PlayerDTO {

    private UUID id;

    @NotNull
    @NotBlank
    private String nickname;

    private Integer score;

    private Integer coin_amt;

    private PlayerLevelDTO playerLevelDTO;

    private Set<PlayerPokemonDTO> playerPokemonDTOs;

    private Set<GameDTO> winGameDTOs;

}
