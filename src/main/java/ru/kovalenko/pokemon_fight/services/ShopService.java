package ru.kovalenko.pokemon_fight.services;

import ru.kovalenko.pokemon_fight.exceptions.NotEnoughMoneyException;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.exceptions.WrongStatusException;
import ru.kovalenko.pokemon_fight.model.*;

import java.util.List;
import java.util.UUID;

/**
 * Service with business logic of the shop.
 *
 * @author da.d.kovalenko
 */
public interface ShopService {

    /**
     * Const for player pokemon name after buying it.
     */
    public static final String NEW_POKEMON_NAME = "New Pokemon";
    /**
     * Const for player pokemon start level after buying it.
     */
    public static final Integer START_POKEMON_LEVEL = 1;
    /**
     * Const for first player pokemon type.
     */
    public static final PokemonType NEW_POKEMON_TYPE = PokemonType.GRASS;

    /**
     * Handles buying skill.
     * @param playerSkillBuyDTO necessary data for buying skill
     */
    PlayerSkillDTO buySkill(PlayerSkillBuyDTO playerSkillBuyDTO) throws NotEnoughMoneyException, NotFoundException;

    /**
     * Handles returning skill.
     * @param playerSkillId identifier of returning skill
     */
    void returnSkill(UUID playerSkillId) throws WrongStatusException, NotFoundException;

    /**
     * Handles buying pokemon.
     * @param playerPokemonBuyDTO necessary data for buying skill
     */
    PlayerPokemonDTO buyPokemon(PlayerPokemonBuyDTO playerPokemonBuyDTO) throws NotEnoughMoneyException, NotFoundException;

    /**
     * Handles initing first pokemon after registration.
     * @param playerId identifier of the player
     */
    PlayerPokemonDTO initPokemon(UUID playerId) throws NotFoundException;

    /**
     * Handles returning list of all available pokemons to buy.
     */
    List<PokemonDTO> getAllPokemons();

    /**
     * Handles returning list of all available skills to buy.
     */
    List<SkillDTO> getAllSkills();
}
