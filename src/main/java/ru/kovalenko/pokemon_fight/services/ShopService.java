package ru.kovalenko.pokemon_fight.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.kovalenko.pokemon_fight.entities.*;
import ru.kovalenko.pokemon_fight.exceptions.NotEnoughMoneyException;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableItemException;
import ru.kovalenko.pokemon_fight.exceptions.WrongStatusException;
import ru.kovalenko.pokemon_fight.mappers.*;
import ru.kovalenko.pokemon_fight.model.*;
import ru.kovalenko.pokemon_fight.repositories.*;
import ru.kovalenko.pokemon_fight.utils.PlayerRepositoryUtil;
import ru.kovalenko.pokemon_fight.utils.PlayerSkillRepositoryUtil;
import ru.kovalenko.pokemon_fight.utils.PokemonRepositoryUtil;
import ru.kovalenko.pokemon_fight.utils.PokemonTransactionRepositoryUtil;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShopService {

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

    private final PlayerRepository playerRepository;
    private final PlayerRepositoryUtil playerRepositoryUtil;
    private final PokemonRepository pokemonRepository;
    private final PokemonRepositoryUtil pokemonRepositoryUtil;
    private final PlayerPokemonRepository playerPokemonRepository;
    private final PokemonLevelRepository pokemonLevelRepository;
    private final SkillTransactionRepository skillTransactionRepository;
    private final PokemonTransactionRepository pokemonTransactionRepository;
    private final PokemonTransactionRepositoryUtil pokemonTransactionRepositoryUtil;

    private final SkillRepository skillRepository;
    private final PlayerSkillRepository playerSkillRepository;
    private final PlayerSkillRepositoryUtil playerSkillRepositoryUtil;

    private final PokemonMapper pokemonMapper;
    private final PlayerPokemonMapper playerPokemonMapper;
    private final SkillMapper skillMapper;
    private final PlayerSkillMapper playerSkillMapper;

    /**
     * Handles initing first pokemon after registration.
     * @param playerId identifier of the player
     */
    @Transactional
    public PlayerPokemonDTO initPokemon(UUID playerId) throws NotFoundException, UnavailableItemException {
        Pokemon initPokemon = pokemonRepository.findByPokemonType(NEW_POKEMON_TYPE);
        return addPokemon(playerId, initPokemon.getId(), null);
    }

    /**
     * Handles returning list of all available pokemons to buy.
     */
    public List<PokemonDTO> getAllPokemons() {
        return pokemonRepository.findAll()
                .stream()
                .filter(pokemon -> pokemon.getAvailable() == true)
                .map(pokemonMapper::pokemonToPokemonDTO)
                .toList();
    }

    /**
     * Handles returning list of all available skills to buy.
     */
    public List<SkillDTO> getAllSkills() {
        return skillRepository.findAll()
                .stream()
                .map(skillMapper::skillToSkillDTO)
                .toList();
    }

    /**
     * Handles buying skill.
     * @param playerSkillBuyDTO necessary data for buying skill
     */
    @Transactional
    public PlayerSkillDTO buySkill(PlayerSkillBuyDTO playerSkillBuyDTO) throws NotEnoughMoneyException, NotFoundException {
        Optional<Player> player = playerRepository.findById(playerSkillBuyDTO.getPlayerId());
        if (player.isEmpty()) {
            throw new NotFoundException();
        }
        Optional<Skill> skill = skillRepository.findById(playerSkillBuyDTO.getSkillId());
        if (skill.isEmpty()) {
            throw new NotFoundException();
        }
        if (player.get().getCoinAmt() < skill.get().getPrice()) {
            throw new NotEnoughMoneyException();
        }
        SkillTransaction transaction = skillTransactionRepository.save(SkillTransaction.builder()
                        .skill(skill.get())
                        .player(player.get())
                        .type(TransactionType.BUY_SKILL)
                        .payAmt(skill.get().getPrice())
                        .build());
        player.get().setCoinAmt(player.get().getCoinAmt() - skill.get().getPrice());
        playerRepository.save(player.get());

        PlayerSkill playerSkill = PlayerSkill.builder()
                .player(player.get())
                .skill(skill.get())
                .buyTransaction(transaction)
                .status(SkillStatus.NEW)
                .build();

        return playerSkillMapper.playerSkillToPlayerSkillDTO(playerSkillRepository.save(playerSkill));
    }

    /**
     * Handles returning skill.
     * @param playerSkillId identifier of returning skill
     */
    @Transactional
    public void returnSkill(UUID playerSkillId) throws WrongStatusException, NotFoundException {
        PlayerSkill playerSkill = playerSkillRepositoryUtil.getPlayerSkillByPlayerSkillId(playerSkillId);
        if (playerSkill.getStatus() == SkillStatus.RETURNED || playerSkill.getStatus() == SkillStatus.USED) {
            throw new WrongStatusException();
        }
        if (playerSkill.getBuyTransaction() == null) {
            throw new NotFoundException();
        }
        SkillTransaction returnTransaction = skillTransactionRepository
                .save(SkillTransaction.builder()
                        .skill(playerSkill.getSkill())
                        .player(playerSkill.getPlayer())
                        .type(TransactionType.RETURN_SKILL)
                        .payAmt(playerSkill.getBuyTransaction().getPayAmt())
                        .build());
        playerSkill.setStatus(SkillStatus.RETURNED);
        playerSkill.setReturnTransaction(returnTransaction);
        playerSkillRepository.save(playerSkill);
        playerSkill.getPlayer().setCoinAmt(playerSkill.getPlayer().getCoinAmt() + returnTransaction.getPayAmt());
        playerRepository.save(playerSkill.getPlayer());
    }

    /**
     * Handles buying pokemon.
     * @param playerPokemonBuyDTO necessary data for buying skill
     */
    @Transactional
    public PlayerPokemonDTO buyPokemon(PlayerPokemonBuyDTO playerPokemonBuyDTO) throws NotEnoughMoneyException, NotFoundException, UnavailableItemException {
        Optional<Player> player = playerRepository.findById(playerPokemonBuyDTO.getPlayerId());
        if (player.isEmpty()) {
            throw new NotFoundException();
        }
        Optional<Pokemon> pokemon = pokemonRepository.findById(playerPokemonBuyDTO.getPokemonId());
        if (pokemon.isEmpty()) {
            throw new NotFoundException();
        }
        if (player.get().getCoinAmt() < pokemon.get().getPrice()) {
            throw new NotEnoughMoneyException();
        }
        PokemonTransaction transaction = pokemonTransactionRepository.save(PokemonTransaction.builder()
                        .pokemon(pokemon.get())
                        .player(player.get())
                        .type(TransactionType.BUY_POKEMON)
                        .payAmt(pokemon.get().getPrice())
                        .build());
        player.get().setCoinAmt(player.get().getCoinAmt() - pokemon.get().getPrice());
        playerRepository.save(player.get());
        return addPokemon(playerPokemonBuyDTO.getPlayerId(), playerPokemonBuyDTO.getPokemonId(), transaction.getId());
    }

    /**
     * Adds new pokemon to player.
     * @param playerId identifier of the player
     * @param pokemonId identifier of the pokemon
     * @param transactionId identifier of the transaction
     */
    PlayerPokemonDTO addPokemon(UUID playerId, UUID pokemonId, UUID transactionId) throws NotFoundException, UnavailableItemException {
        Pokemon pokemon = pokemonRepositoryUtil.getPokemonByPokemonId(pokemonId);
        if (pokemon.getAvailable() == false) {
            throw new UnavailableItemException();
        }
        PlayerPokemon playerPokemon = PlayerPokemon.builder()
                .name(NEW_POKEMON_NAME)
                .player(playerRepositoryUtil.getPlayerByPlayerId(playerId))
                .pokemon(pokemonRepositoryUtil.getPokemonByPokemonId(pokemonId))
                .pokemonLevel(pokemonLevelRepository.findByNumber(START_POKEMON_LEVEL))
                .winAmt(0)
                .build();
        if (transactionId != null) {
            playerPokemon.setTransaction(pokemonTransactionRepositoryUtil.getPokemonTransactionByPokemonTransactionId(transactionId));
        }
        return playerPokemonMapper.playerPokemonToPlayerPokemonDTO(playerPokemonRepository.save(playerPokemon));
    }
}
