package ru.kovalenko.pokemon_fight.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.kovalenko.pokemon_fight.entities.BuyTransaction;
import ru.kovalenko.pokemon_fight.entities.PlayerPokemon;
import ru.kovalenko.pokemon_fight.entities.Pokemon;
import ru.kovalenko.pokemon_fight.exceptions.InvalidDataException;
import ru.kovalenko.pokemon_fight.exceptions.NotEnoughMoneyException;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.entities.Player;
import ru.kovalenko.pokemon_fight.mappers.PlayerMapper;
import ru.kovalenko.pokemon_fight.mappers.PlayerPokemonMapper;
import ru.kovalenko.pokemon_fight.model.PlayerDTO;
import ru.kovalenko.pokemon_fight.model.PlayerPokemonDTO;
import ru.kovalenko.pokemon_fight.model.PokemonType;
import ru.kovalenko.pokemon_fight.model.TransactionType;
import ru.kovalenko.pokemon_fight.repositories.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class PlayerServiceImpl implements PlayerService {

    private final PlayerRepository playerRepository;
    private final PlayerMapper playerMapper;


    private final PlayerLevelRepository playerLevelRepository;
    private final PokemonLevelRepository pokemonLevelRepository;
    private final PlayerPokemonRepository playerPokemonRepository;
    private final PlayerPokemonMapper playerPokemonMapper;

    private final PokemonRepository pokemonRepository;
    private final BuyTransactionRepository buyTransactionRepository;

    public static final String NEW_POKEMON_NAME = "New Pokemon";
    public static final Integer START_COIN_AMT = 100;
    public static final Integer START_SCORE = 0;
    public static final Integer START_PLAYER_LEVEL = 1;
    public static final Integer START_POKEMON_LEVEL = 1;

    @Override
    public Optional<PlayerDTO> getPlayerByNickname(PlayerDTO playerDTO) {
        return Optional.ofNullable(playerMapper.playerToPlayerDTO(playerRepository.findByNickname(playerDTO.getNickname())));
    }

    @Override
    public Optional<PlayerDTO> getPlayerById(UUID playerId) {
        return Optional.ofNullable(playerMapper.playerToPlayerDTO(playerRepository.findById(playerId).orElse(null)));
    }

    @Override
    public PlayerDTO postPlayer(PlayerDTO playerDTO) throws InvalidDataException {
        if (playerRepository.findByNickname(playerDTO.getNickname()) != null) {
            throw new InvalidDataException();
        }
        Player player = playerMapper.playerDTOToPlayer(playerDTO);
        player.setCoinAmt(START_COIN_AMT);
        player.setScore(START_SCORE);
        player.setPlayerLevel(playerLevelRepository.findByNumber(START_PLAYER_LEVEL));
        Player savedPlayer = playerRepository.save(player);
        Pokemon pokemon = pokemonRepository.findByPokemonType(PokemonType.GRASS);
        addPokemon(savedPlayer.getId(), pokemon.getId(), null);
        return playerMapper.playerToPlayerDTO(savedPlayer);
    }

    @Override
    public PlayerPokemonDTO buyPokemon(UUID playerId, UUID pokemonId) {
        Optional<Player> player = playerRepository.findById(playerId);
        if (player.isEmpty()) {
            throw new NotFoundException();
        }
        Optional<Pokemon> pokemon = pokemonRepository.findById(pokemonId);
        if (pokemon.isEmpty()) {
            throw new NotFoundException();
        }
        if (player.get().getCoinAmt() < pokemon.get().getPrice()) {
            throw new NotEnoughMoneyException();
        }
        BuyTransaction buyTransaction = buyTransactionRepository.save(BuyTransaction.builder()
                .type(TransactionType.BUY_POKEMON)
                .payAmt(pokemon.get().getPrice())
                .build());
        player.get().setCoinAmt(player.get().getCoinAmt() - pokemon.get().getPrice());
        playerRepository.save(player.get());
        return addPokemon(playerId, pokemonId, buyTransaction.getId());
    }

    @Override
    public Optional<PlayerPokemonDTO> getPlayerPokemon(UUID pokemonId) {
        return Optional.ofNullable(playerPokemonMapper.playerPokemonToPlayerPokemonDTO(playerPokemonRepository.findById(pokemonId).orElse(null)));
    }

    @Override
    public List<PlayerPokemonDTO> getPlayerPokemons(UUID playerId) {
        if (playerRepository.findById(playerId).isEmpty()) {
            throw new NotFoundException();
        }
        return  playerPokemonRepository.findAllByPlayerId(playerId)
                .stream()
                .map(playerPokemonMapper::playerPokemonToPlayerPokemonDTO)
                .collect(Collectors.toList());
    }

    PlayerPokemonDTO addPokemon(UUID playerId, UUID pokemonId, UUID transactionId) {
        PlayerPokemon playerPokemon = PlayerPokemon.builder()
                .name(NEW_POKEMON_NAME)
                .player(playerRepository.findById(playerId).orElseThrow(NotFoundException::new))
                .pokemon(pokemonRepository.findById(pokemonId).orElseThrow(NotFoundException::new))
                .pokemonLevel(pokemonLevelRepository.findByNumber(START_POKEMON_LEVEL))
                .build();
        if (transactionId != null) {
            playerPokemon.setTransaction(buyTransactionRepository.findById(transactionId).orElseThrow(NotFoundException::new));
        }
        return playerPokemonMapper.playerPokemonToPlayerPokemonDTO(playerPokemonRepository.save(playerPokemon));
    }
}
