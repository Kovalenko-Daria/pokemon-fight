package ru.kovalenko.pokemon_fight.mappers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.GamePokemon;
import ru.kovalenko.pokemon_fight.model.GamePokemonDTO;

@Component
@RequiredArgsConstructor
public class GamePokemonMapperImpl implements GamePokemonMapper {
    private final PlayerPokemonMapper playerPokemonMapper;

    @Override
    public GamePokemonDTO gamePokemonToGamePokemonDTO(GamePokemon gamePokemon) {
        if (gamePokemon == null) {
            return null;
        }
        return GamePokemonDTO.builder()
                .id(gamePokemon.getId())
                .hp(gamePokemon.getHp())
                .playerPokemon(playerPokemonMapper.playerPokemonToPlayerPokemonDTO(gamePokemon.getPlayerPokemon()))
                .build();
    }
}
