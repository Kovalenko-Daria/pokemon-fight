package ru.kovalenko.pokemon_fight.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import ru.kovalenko.pokemon_fight.entities.*;
import ru.kovalenko.pokemon_fight.events.GameMoveEvent;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableItemException;
import ru.kovalenko.pokemon_fight.mappers.GameActionMapper;
import ru.kovalenko.pokemon_fight.mappers.GameMapper;
import ru.kovalenko.pokemon_fight.mappers.GamePokemonMapper;
import ru.kovalenko.pokemon_fight.model.*;
import ru.kovalenko.pokemon_fight.repositories.*;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Random;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GameServiceImpl implements GameService {

    private final GameRepository gameRepository;
    private final GamePokemonRepository gamePokemonRepository;
    private final PlayerPokemonRepository playerPokemonRepository;
    private final PlayerSkillRepository playerSkillRepository;
    private final PlayerRepository playerRepository;
    private final PlayerLevelRepository playerLevelRepository;
    private final PokemonLevelRepository pokemonLevelRepository;
    private final SkillRepository skillRepository;
    private final GameMapper gameMapper;
    private final GamePokemonMapper gamePokemonMapper;
    private final GameActionRepository gameActionRepository;
    private final GameActionMapper gameActionMapper;
    private final ApplicationEventPublisher publisher;
    private final ObjectMapper mapper;

    @Transactional
    @Override
    public GameDTO startGame(StartGameDTO startGameDTO) throws NotFoundException {
        Game newGame = Game.builder()
                .type(startGameDTO.getGameType())
                .status(NEW_GAME_STATUS)
                .build();
        gameRepository.save(newGame);
        PlayerPokemon playerPokemon = playerPokemonRepository.findById(startGameDTO.getPlayerPokemonId()).orElseThrow(NotFoundException::new);
        GamePokemon newGamePokemon = GamePokemon.builder()
                .game(newGame)
                .playerPokemon(playerPokemon)
                .hp(GAME_POKEMON_HP * playerPokemon.getPokemonLevel().getNumber())
                .build();
        gamePokemonRepository.save(newGamePokemon);
        if (startGameDTO.getGameType() == GameType.COMPUTER) {
            addComputerPokemon(newGame.getId());
        }
        return gameMapper.gameToGameDTO(newGame);
    }

    @Override
    public GameDataWSDTO getGameData(UUID gameId) throws NotFoundException {
        Game game = gameRepository.findById(gameId).orElseThrow(NotFoundException::new);
        List<GamePokemon> gamePokemons = gamePokemonRepository.findAllByGameIdWithSkills(gameId);

        return GameDataWSDTO.builder()
                .game(gameMapper.gameToGameDTO(game))
                .gamePokemons(gamePokemons.stream()
                        .map(gamePokemonMapper::gamePokemonToGamePokemonDTO)
                        .toList())
                .build();
    }

    @Transactional
    @Override
    public GameActionDTO createMoveComputer(UUID gameId) throws NotFoundException {
        UUID computerId = playerRepository.findByNickname("computer").getId();
        GamePokemon computerGamePokemon = gamePokemonRepository.findByGameIdAndPlayerPokemonPlayerId(gameId, computerId);
        GamePokemon playerGamePokemon = gamePokemonRepository.findByGameIdAndPlayerPokemonPlayerIdNot(gameId, computerId);
        return GameActionDTO.builder()
                .gameId(gameId)
                .attackGamePokemonId(computerGamePokemon.getId())
                .attackSkillId(computerGamePokemon.getPlayerPokemon().getPokemon().getDefaultSkills().stream().findFirst().orElseThrow(NotFoundException::new).getId())
                .defenseGamePokemonId(playerGamePokemon.getId())
                .build();
    }

    @Override
    public GameDataWSDTO movePlayer(GameActionDTO playerGameActionDTO) throws NotFoundException, UnavailableItemException {
        useSkill(playerGameActionDTO);
        GameDataWSDTO gameDataWSDTO = getGameData(playerGameActionDTO.getGameId());
        publisher.publishEvent(new GameMoveEvent(gameDataWSDTO));
        return gameDataWSDTO;
    }

    @Override
    public GameDataWSDTO moveComputer(GameActionDTO playerGameActionDTO) throws NotFoundException, UnavailableItemException {
        useSkill(playerGameActionDTO);
        GameDataWSDTO gameDataWSDTO = getGameData(playerGameActionDTO.getGameId());
        return gameDataWSDTO;
    }

    @Transactional
    void useSkill(GameActionDTO playerGameActionDTO) throws UnavailableItemException, NotFoundException {
        System.out.println(mapper.writeValueAsString(playerGameActionDTO));
        Skill attackSkill = skillRepository.findById(playerGameActionDTO.getAttackSkillId()).orElseThrow(NotFoundException::new);
        GamePokemon attackGamePokemon = gamePokemonRepository.findByIdWithSkills(playerGameActionDTO.getAttackGamePokemonId())
                .orElseThrow(NotFoundException::new);
        PlayerPokemon playerPokemon = attackGamePokemon.getPlayerPokemon();
        Pokemon pokemon = playerPokemon.getPokemon();
        List<Skill> defaultSkills = pokemon.getDefaultSkills()
                .stream()
                .filter(skill -> skill.getId().equals(playerGameActionDTO.getAttackSkillId()))
                .toList();
        if (defaultSkills.isEmpty()) {
            UUID playerId = playerPokemon.getPlayer().getId();
            List<PlayerSkill> availableSkills = playerSkillRepository.findAllByPlayerIdAndSkillIdAndStatus(playerId, playerGameActionDTO.getAttackSkillId(), SkillStatus.NEW);
            if (availableSkills.isEmpty()) {
                throw new UnavailableItemException("Unavailable item chosen");
            }
            PlayerSkill playerSkill = availableSkills.get(0);
            playerSkill.setStatus(SkillStatus.USED);
            playerSkillRepository.save(playerSkill);
        }
        attackGamePokemon.setHp(attackGamePokemon.getHp() + attackSkill.getHeal());
        gamePokemonRepository.save(attackGamePokemon);
        GamePokemon defenseGamePokemon = gamePokemonRepository.findById(playerGameActionDTO.getDefenseGamePokemonId()).orElseThrow(NotFoundException::new);
        defenseGamePokemon.setHp(Math.max(defenseGamePokemon.getHp() - attackSkill.getHarm(), 0));
        gamePokemonRepository.save(defenseGamePokemon);
        gameActionRepository.save(gameActionMapper.gameActionDTOToGameAction(playerGameActionDTO));
        updateGame(playerGameActionDTO.getGameId());
    }

    void updateGame(UUID gameId) throws NotFoundException {
        Game game = gameRepository.findById(gameId).orElseThrow(NotFoundException::new);
        List<GamePokemon> gamePokemons = gamePokemonRepository.findAllByGameId(gameId);
        game.setStatus(GameStatus.IN_PROGRESS);
        if (gamePokemons.stream()
                .anyMatch(gamePokemon -> gamePokemon.getHp() == 0)) {
            game.setStatus(GameStatus.FINISHED);
            Player winnerPlayer = gamePokemons.stream().filter(gamePokemon -> gamePokemon.getHp() > 0).findFirst().orElseThrow(NotFoundException::new)
                    .getPlayerPokemon()
                    .getPlayer();
            PlayerPokemon playerPokemon = gamePokemons.stream().filter(gamePokemon -> gamePokemon.getHp() > 0).findFirst().orElseThrow(NotFoundException::new)
                    .getPlayerPokemon();
            game.setWinnerPlayer(winnerPlayer);
            if (!winnerPlayer.getNickname().equals("computer")) {
                winnerPlayer.setCoinAmt(winnerPlayer.getCoinAmt() + COIN_WIN);
                winnerPlayer.setScore(winnerPlayer.getScore() +  SCORE_WIN);
                PlayerLevel playerLevel = playerLevelRepository.findFirstByStartScoreLessThanEqualOrderByNumberDesc(winnerPlayer.getScore());
                winnerPlayer.setPlayerLevel(playerLevel);
                playerRepository.save(winnerPlayer);
                playerPokemon.setWinAmt(playerPokemon.getWinAmt() + 1);
                PokemonLevel pokemonLevel = pokemonLevelRepository.findFirstByStartWinAmtLessThanEqualOrderByNumberDesc(playerPokemon.getWinAmt());
                playerPokemon.setPokemonLevel(pokemonLevel);
                playerPokemonRepository.save(playerPokemon);
            }
       }
        gameRepository.save(game);
    }

    void addComputerPokemon(UUID gameId) throws NotFoundException {
        UUID computerId = playerRepository.findByNickname("computer").getId();
        List<PlayerPokemon> computerPokemons = playerPokemonRepository.findAllByPlayerId(computerId);
        Random rand = new Random();
        int randomIndex = rand.nextInt(computerPokemons.size());
        PlayerPokemon playerPokemon = playerPokemonRepository.findById(computerPokemons.get(randomIndex).getId()).orElseThrow(NotFoundException::new);
        GamePokemon computerGamePokemon = GamePokemon.builder()
                .game(gameRepository.findById(gameId).orElseThrow(NotFoundException::new))
                .playerPokemon(playerPokemon)
                .hp(GAME_POKEMON_HP * playerPokemon.getPokemonLevel().getNumber())
                .build();
        gamePokemonRepository.save(computerGamePokemon);
    }
}
