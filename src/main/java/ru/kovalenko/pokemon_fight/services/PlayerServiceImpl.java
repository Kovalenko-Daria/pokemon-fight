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

    private static final String NEW_POKEMON_NAME = "New Pokemon";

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
        player.setCoinAmt(100);
        player.setScore(0);
        player.setPlayerLevel(playerLevelRepository.findByNumber(1));
        Player savedPlayer = playerRepository.save(player);
        Pokemon pokemon = pokemonRepository.findByPokemonType(PokemonType.GRASS);
        addPokemon(savedPlayer.getId(), pokemon.getId(), null);
        return playerMapper.playerToPlayerDTO(savedPlayer);
    }

    @Override
    public List<PlayerPokemonDTO> buyPokemon(UUID playerId, UUID pokemonId) {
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
        BuyTransaction buyTransaction = BuyTransaction.builder()
                .type(TransactionType.BUY_POKEMON)
                .payAmt(pokemon.get().getPrice())
                .build();
        player.get().setCoinAmt(player.get().getCoinAmt() - pokemon.get().getPrice());
        playerRepository.save(player.get());
        addPokemon(playerId, pokemonId, buyTransaction.getId());
        return playerPokemonRepository.findAllByPlayerId(playerId)
                .stream()
                .map(playerPokemonMapper::playerPokemonToPlayerPokemonDTO)
                .collect(Collectors.toList());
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

    void addPokemon(UUID playerId, UUID pokemonId, UUID transactionId) {
        PlayerPokemon playerPokemon = PlayerPokemon.builder()
                .name(NEW_POKEMON_NAME)
                .player(playerRepository.findById(playerId).orElseThrow(NotFoundException::new))
                .pokemon(pokemonRepository.findById(pokemonId).orElseThrow(NotFoundException::new))
                .pokemonLevel(pokemonLevelRepository.findByNumber(1))
                .build();
        if (transactionId != null) {
            playerPokemon.setTransaction(buyTransactionRepository.findById(transactionId).orElseThrow(NotFoundException::new));
        }
        playerPokemonRepository.save(playerPokemon);
    }
}
