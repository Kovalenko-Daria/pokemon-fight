package ru.kovalenko.pokemon_fight.mappers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.PlayerPokemon;
import ru.kovalenko.pokemon_fight.model.PlayerPokemonDTO;
import ru.kovalenko.pokemon_fight.model.PokemonDTO;

@Component
@RequiredArgsConstructor
public class PlayerPokemonMapper {

    private final PokemonMapper pokemonMapper;

    public PlayerPokemonDTO playerPokemonToPlayerPokemonDTO(PlayerPokemon playerPokemon) {
        if (playerPokemon == null) {
            return null;
        }
        PokemonDTO pokemonDTO = pokemonMapper.pokemonToPokemonDTO(playerPokemon.getPokemon());
        return PlayerPokemonDTO.builder()
                .id(playerPokemon.getId())
                .name(playerPokemon.getName())
                .pokemonType(pokemonDTO.getPokemonType())
                .pokemonLevel(playerPokemon.getPokemonLevel().getNumber())
                .defaultSkills(pokemonDTO.getDefaultSkillDTOs())
                .winAmt(playerPokemon.getWinAmt())
                .storyFlg(playerPokemon.getStoryFlg())
                .imageName(pokemonDTO.getImageName())
                .playerId(playerPokemon.getPlayer().getId())
                .pokemonId(playerPokemon.getPokemon().getId())
                .transactionId((playerPokemon.getTransaction() != null) ? playerPokemon.getTransaction().getId() : null)
                .build();
    }
}
