package ru.kovalenko.pokemon_fight.mappers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.Pokemon;
import ru.kovalenko.pokemon_fight.model.PokemonDTO;
import ru.kovalenko.pokemon_fight.model.PokemonType;

import java.util.HashSet;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PokemonMapperImpl implements PokemonMapper {

    private final SkillMapper skillMapper;

    @Override
    public Pokemon pokemonDTOToPokemon(PokemonDTO pokemonDTO) {
        if (pokemonDTO == null) {
            return null;
        }
        Pokemon pokemon = new Pokemon();
        pokemon.setId(pokemonDTO.getId());
        pokemon.setPokemonType(pokemonDTO.getPokemonType());
        pokemon.setPrice(pokemonDTO.getPrice());
        pokemon.setDefaultSkills(new HashSet<>());
        pokemon.setImageName(pokemonDTO.getImageName());
        return pokemon;
    }

    @Override
    public PokemonDTO pokemonToPokemonDTO(Pokemon pokemon) {
        if (pokemon == null) {
            return null;
        }
        PokemonDTO pokemonDTO = new PokemonDTO();
        pokemonDTO.setId(pokemon.getId());
        pokemonDTO.setPokemonType(pokemon.getPokemonType());
        pokemonDTO.setPrice(pokemon.getPrice());
        pokemonDTO.setImageName(pokemon.getImageName());
        pokemonDTO.setDefaultSkillDTOs(pokemon.getDefaultSkills().stream().map(skillMapper::skillToSkillDTO).collect(Collectors.toSet()));
        return pokemonDTO;
    }
}
