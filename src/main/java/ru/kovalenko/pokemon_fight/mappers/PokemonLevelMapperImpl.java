package ru.kovalenko.pokemon_fight.mappers;

import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.PokemonLevel;
import ru.kovalenko.pokemon_fight.model.PokemonLevelDTO;

@Component
public class PokemonLevelMapperImpl implements PokemonLevelMapper {

    @Override
    public PokemonLevel pokemonLevelDTOToPokemonLevel(PokemonLevelDTO pokemonLevelDTO) {
        if (pokemonLevelDTO == null) {
            return null;
        }
        PokemonLevel pokemonLevel = new PokemonLevel();
        pokemonLevel.setId(pokemonLevelDTO.getId());
        pokemonLevel.setNumber(pokemonLevelDTO.getNumber());
        pokemonLevel.setStartWinAmt(pokemonLevelDTO.getStartWinAmt());
        return pokemonLevel;
    }

    @Override
    public PokemonLevelDTO pokemonLevelToPokemonLevelDTO(PokemonLevel pokemonLevel) {
        if (pokemonLevel == null) {
            return null;
        }
        PokemonLevelDTO pokemonLevelDTO = new PokemonLevelDTO();
        pokemonLevelDTO.setId(pokemonLevel.getId());
        pokemonLevelDTO.setNumber(pokemonLevel.getNumber());
        pokemonLevelDTO.setStartWinAmt(pokemonLevel.getStartWinAmt());
        return pokemonLevelDTO;
    }
}
