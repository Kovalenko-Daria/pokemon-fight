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
    public GamePokemon gamePokemonDTOToGamePokemon(GamePokemonDTO gamePokemonDTO) {
        if (gamePokemonDTO == null) {
            return null;
        }
        GamePokemon gamePokemon = new GamePokemon();
        gamePokemon.setId(gamePokemonDTO.getId());
        gamePokemon.setHp(gamePokemonDTO.getHp());
        return gamePokemon;
    }

    @Override
    public GamePokemonDTO gamePokemonToGamePokemonDTO(GamePokemon gamePokemon) {
        if (gamePokemon == null) {
            return null;
        }
        GamePokemonDTO gamePokemonDTO = new GamePokemonDTO();
        gamePokemonDTO.setId(gamePokemon.getId());
        gamePokemonDTO.setHp(gamePokemon.getHp());
        gamePokemonDTO.setPlayerPokemon(playerPokemonMapper.playerPokemonToPlayerPokemonDTO(gamePokemon.getPlayerPokemon()));
        return gamePokemonDTO;
    }
}
