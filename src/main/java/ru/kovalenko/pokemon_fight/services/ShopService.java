package ru.kovalenko.pokemon_fight.services;

import ru.kovalenko.pokemon_fight.model.*;

import java.util.List;
import java.util.UUID;

public interface ShopService {
    public static final String NEW_POKEMON_NAME = "New Pokemon";
    public static final Integer START_POKEMON_LEVEL = 1;
    public static final PokemonType NEW_POKEMON_TYPE = PokemonType.GRASS;

    PlayerSkillDTO buySkill(PlayerSkillBuyDTO playerSkillBuyDTO);

    void returnSkill(UUID playerSkillId);

    PlayerPokemonDTO buyPokemon(PlayerPokemonBuyDTO playerPokemonBuyDTO);

    PlayerPokemonDTO initPokemon(UUID playerId);

    List<PokemonDTO> getAllPokemons();

    List<SkillDTO> getAllSkills();
}
