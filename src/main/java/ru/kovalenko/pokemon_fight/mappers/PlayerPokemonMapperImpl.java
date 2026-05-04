package ru.kovalenko.pokemon_fight.mappers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.PlayerPokemon;
import ru.kovalenko.pokemon_fight.model.PlayerPokemonDTO;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PlayerPokemonMapperImpl implements PlayerPokemonMapper {

    private final SkillMapper skillMapper;

    @Override
    public PlayerPokemon playerPokemonDTOToPlayerPokemon(PlayerPokemonDTO playerPokemonDTO) {
        if (playerPokemonDTO == null) {
            return null;
        }
        PlayerPokemon playerPokemon = new PlayerPokemon();
        playerPokemon.setId(playerPokemonDTO.getId());
        playerPokemon.setName(playerPokemonDTO.getName());
        playerPokemon.setWinAmt(playerPokemonDTO.getWinAmt());
        return playerPokemon;
    }

    @Override
    public PlayerPokemonDTO playerPokemonToPlayerPokemonDTO(PlayerPokemon playerPokemon) {
        if (playerPokemon == null) {
            return null;
        }
        PlayerPokemonDTO playerPokemonDTO = new PlayerPokemonDTO();
        playerPokemonDTO.setId(playerPokemon.getId());
        playerPokemonDTO.setName(playerPokemon.getName());
        playerPokemonDTO.setPokemonType(playerPokemon.getPokemon().getPokemonType());
        playerPokemonDTO.setPokemonLevel(playerPokemon.getPokemonLevel().getNumber());
        if (playerPokemon.getTransaction() != null) {
            playerPokemonDTO.setTransactionId(playerPokemon.getTransaction().getId());
        }
        playerPokemonDTO.setWinAmt(playerPokemon.getWinAmt());
        // Берём imageName из связанного Pokemon
        if (playerPokemon.getPokemon() != null) {
            playerPokemonDTO.setImageName(playerPokemon.getPokemon().getImageName());
        }
        playerPokemonDTO.setDefaultSkills(playerPokemon.getPokemon().getDefaultSkills().stream().map(skillMapper::skillToSkillDTO).collect(Collectors.toSet()));
        return playerPokemonDTO;
    }
}
