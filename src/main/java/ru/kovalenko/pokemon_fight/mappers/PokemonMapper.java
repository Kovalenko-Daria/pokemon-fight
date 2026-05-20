package ru.kovalenko.pokemon_fight.mappers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.Pokemon;
import ru.kovalenko.pokemon_fight.model.PokemonDTO;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PokemonMapper {

    private final SkillMapper skillMapper;

    public PokemonDTO pokemonToPokemonDTO(Pokemon pokemon) {
        if (pokemon == null) {
            return null;
        }
        return PokemonDTO.builder()
                .id(pokemon.getId())
                .pokemonType(pokemon.getPokemonType())
                .price(pokemon.getPrice())
                .imageName(pokemon.getImageName())
                .available(pokemon.getAvailable())
                .defaultSkillDTOs((pokemon.getDefaultSkills() != null) ?
                        pokemon.getDefaultSkills()
                        .stream()
                        .map(skillMapper::skillToSkillDTO)
                        .collect(Collectors.toSet()) : null)
                .build();
    }
}
