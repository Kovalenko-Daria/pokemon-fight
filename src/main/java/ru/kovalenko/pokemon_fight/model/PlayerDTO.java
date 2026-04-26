package ru.kovalenko.pokemon_fight.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.Set;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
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
