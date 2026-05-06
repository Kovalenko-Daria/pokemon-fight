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
    public PokemonDTO pokemonToPokemonDTO(Pokemon pokemon) {
        if (pokemon == null) {
            return null;
        }
        return PokemonDTO.builder()
                .id(pokemon.getId())
                .pokemonType(pokemon.getPokemonType())
                .price(pokemon.getPrice())
                .imageName(pokemon.getImageName())
                .defaultSkillDTOs((pokemon.getDefaultSkills() != null)?
                        pokemon.getDefaultSkills()
                        .stream()
                        .map(skillMapper::skillToSkillDTO)
                        .collect(Collectors.toSet()) : null)
                .build();
    }
}
