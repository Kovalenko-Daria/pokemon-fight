package ru.kovalenko.pokemon_fight.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.kovalenko.pokemon_fight.entities.*;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableItemException;
import ru.kovalenko.pokemon_fight.exceptions.UnavailableStoryException;
import ru.kovalenko.pokemon_fight.exceptions.WrongAmountPokemonException;
import ru.kovalenko.pokemon_fight.mappers.*;
import ru.kovalenko.pokemon_fight.model.*;
import ru.kovalenko.pokemon_fight.repositories.*;
import ru.kovalenko.pokemon_fight.utils.*;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static ru.kovalenko.pokemon_fight.services.GameService.COMPUTER_NICKNAME;

/**
 * Service with business logic of the story mode.
 *
 * @author da.d.kovalenko
 */
@Service
@RequiredArgsConstructor
public class StoryService {

    public static final Integer STORY_POKEMON_HP = 1000;

    public static final StoryProgressStatus NEW_STORY_PROGRESS_STATUS = StoryProgressStatus.NEW;
    public static final StoryProgressStatus GIVE_UP_STORY_PROGRESS_STATUS = StoryProgressStatus.LOOSE;
    public static final List<StoryProgressStatus> FINAL_STORY_PROGRESS_STATUS = List.of(StoryProgressStatus.LOOSE, StoryProgressStatus.WIN);

    public static final StoryLevelProgressStatus NEW_STORY_LEVEL_PROGRESS_STATUS = StoryLevelProgressStatus.NEW;
    public static final StoryLevelProgressStatus GIVE_UP_STORY_LEVEL_STATUS = StoryLevelProgressStatus.LOOSE;

    public static final List<StoryLevelProgressStatus> ACTIVE_STORY_LEVEL_PROGRESS_STATUS = List.of(StoryLevelProgressStatus.NEW, StoryLevelProgressStatus.IN_PROGRESS);
    public static final List<StoryLevelProgressStatus> FINAL_STORY_LEVEL_PROGRESS_STATUS = List.of(StoryLevelProgressStatus.LOOSE, StoryLevelProgressStatus.WIN);

    /**
     * Const for amount of actions needed to be done to use ultimate.
     */
    public static final Integer MIN_NORMAL_ACTIONS_BEFORE_ULTIMATE = 3;
    /**
     * Const for amount of actions in ultimate.
     */
    public static final Integer MAX_ULTIMATE_ACTIONS = 3;

    private final PlayerRepositoryUtil playerRepositoryUtil;
    private final StoryRepository storyRepository;
    private final StoryProgressRepository storyProgressRepository;
    private final StoryLevelProgressRepository storyLevelProgressRepository;
    private final StoryRepositoryUtil storyRepositoryUtil;
    private final StoryProgressRepositoryUtil storyProgressRepositoryUtil;
    private final StoryLevelRepositoryUtil storyLevelRepositoryUtil;
    private final StoryMapper storyMapper;
    private final StoryProgressMapper storyProgressMapper;
    private final StoryLevelProgressMapper storyLevelProgressMapper;
    private final PlayerPokemonRepositoryUtil playerPokemonRepositoryUtil;
    private final PlayerPokemonMapper playerPokemonMapper;
    private final SkillRepositoryUtil skillRepositoryUtil;
    private final PlayerSkillRepository playerSkillRepository;
    private final StoryLevelProgressRepositoryUtil storyLevelProgressRepositoryUtil;
    private final StoryLevelUtil storyLevelUtil;
    private final PlayerLevelRepository playerLevelRepository;
    private final PlayerRepository playerRepository;
    private final PlayerPokemonRepository playerPokemonRepository;
    private final PokemonLevelRepository pokemonLevelRepository;
    private final StoryActionRepository storyActionRepository;
    private final StoryActionMapper storyActionMapper;

    private final LevelUtil levelUtil;

    public List<StoryDTO> getAvailableStories() {
        return storyRepository.findAllByAvailability(true)
                .stream()
                .map(storyMapper::storyToStoryDTO)
                .toList();
    }

    public StoryLevelDTO getNextStoryLevel(UUID storyProgressId) throws NotFoundException {
        return storyProgressMapper.storyProgressToStoryLevelDTO(
                storyProgressRepositoryUtil.getStoryProgressByStoryProgressId(storyProgressId));
    }

    @Transactional
    public StoryProgressDTO startStory(StartStoryDTO startStoryDTO) throws NotFoundException {
        Player player = playerRepositoryUtil.getPlayerByPlayerId(startStoryDTO.getPlayerId());
        Story story = storyRepositoryUtil.getStoryByStoryIdAndAvailability(startStoryDTO.getStoryId(), true);
        return storyProgressMapper.storyProgressToStoryProgressDTO(
                storyProgressRepository.save(StoryProgress.builder()
                        .status(NEW_STORY_PROGRESS_STATUS)
                        .player(player)
                        .story(story)
                        .nextStoryLevel(storyLevelRepositoryUtil.getStoryLevelByStoryLevelId(story.getStoryLevelList().getFirst()))
                .build()));
    }

    @Transactional
    public void giveUpStory(UUID storyProgressId) throws NotFoundException {
        StoryProgress storyProgress = storyProgressRepositoryUtil.getStoryProgressByStoryProgressId(storyProgressId);
        Optional<StoryLevelProgress> storyLevelProgress = storyLevelProgressRepositoryUtil.getStoryLevelProgressByStoryProgressId(storyProgressId);
        if (storyLevelProgress.isPresent()) {
            storyLevelProgress.get().setStatus(GIVE_UP_STORY_LEVEL_STATUS);
            storyLevelProgressRepository.save(storyLevelProgress.get());
        }
        storyProgress.setStatus(GIVE_UP_STORY_PROGRESS_STATUS);
        storyProgressRepository.save(storyProgress);
    }

    @Transactional
    public StoryLevelProgressDTO startNextStoryLevel(UUID storyProgressId, StoryLevelStartDTO storyLevelStartDTO) throws NotFoundException, UnavailableStoryException, WrongAmountPokemonException {
        StoryProgress storyProgress = validateStoryProgress(storyProgressId);
        Optional<StoryLevelProgress> currentStoryLevelProgress = storyLevelProgressRepositoryUtil.getStoryLevelProgressByStoryProgressId(storyProgressId);
        if (currentStoryLevelProgress.isPresent()) {
            return storyLevelProgressMapper.storyLevelProgressToStoryLevelProgressDTO(currentStoryLevelProgress.get());
        }
        Integer pokemonAmount = levelUtil.getStoryLevelPokemonAmount(storyProgress.getNextStoryLevel().getStoryLevelName());
        if (pokemonAmount != storyLevelStartDTO.getPlayerPokemonIds().size()) {
            throw new WrongAmountPokemonException();
        }

        List<StoryLevelPokemonDTO> storyLevelPokemonDTOList = new ArrayList<>();
        for (UUID playerPokemonId : storyLevelStartDTO.getPlayerPokemonIds()) {
            PlayerPokemon playerPokemon = playerPokemonRepositoryUtil.getPlayerPokemonByPlayerPokemonId(playerPokemonId);
            storyLevelPokemonDTOList.add(StoryLevelPokemonDTO.builder()
                    .playerPokemon(playerPokemonMapper.playerPokemonToPlayerPokemonDTO(playerPokemon))
                    .hp(STORY_POKEMON_HP * playerPokemon.getPokemonLevel().getNumber())
                    .ultimateAmt(0)
                    .normalAmt(0)
                    .build());
        }
        for (UUID computerPokemonId : storyProgress.getNextStoryLevel().getStoryPokemonList()) {
            PlayerPokemon playerPokemon = playerPokemonRepositoryUtil.getPlayerPokemonByPlayerPokemonId(computerPokemonId);
            storyLevelPokemonDTOList.add(StoryLevelPokemonDTO.builder()
                    .playerPokemon(playerPokemonMapper.playerPokemonToPlayerPokemonDTO(playerPokemon))
                    .hp(STORY_POKEMON_HP * playerPokemon.getPokemonLevel().getNumber())
                    .ultimateAmt(0)
                    .normalAmt(0)
                    .build());
        }
        return storyLevelProgressMapper.storyLevelProgressToStoryLevelProgressDTO(
                storyLevelProgressRepository.save(StoryLevelProgress.builder()
                                .storyLevel(storyProgress.getNextStoryLevel())
                                .storyProgress(storyProgress)
                                .status(NEW_STORY_LEVEL_PROGRESS_STATUS)
                                .storyLevelPokemonList(storyLevelPokemonDTOList)
                        .build())
        );
    }

    private StoryProgress validateStoryProgress(UUID storyProgressId) throws UnavailableStoryException, NotFoundException {
        StoryProgress storyProgress = storyProgressRepositoryUtil.getStoryProgressByStoryProgressId(storyProgressId);
        if (FINAL_STORY_PROGRESS_STATUS.contains(storyProgress.getStatus()) || storyProgress.getNextStoryLevel() == null) {
            throw new UnavailableStoryException();
        }
        return storyProgress;
    }

    /**
     * Handles registering move of player in the story level.
     *
     * @param storyLevelActionDTO data describing move
     */
    @Transactional
    public StoryLevelDataWSDTO movePlayer(StoryLevelActionDTO storyLevelActionDTO) throws NotFoundException, UnavailableItemException {
        doStoryAction(storyLevelActionDTO);
        return getStoryLevelData(storyLevelActionDTO.getStoryLevelProgressId());
    }

    /**
     * Handles registering move in the story level.
     *
     * @param storyLevelActionDTO data describing move
     */
    void doStoryAction(StoryLevelActionDTO storyLevelActionDTO) throws NotFoundException, UnavailableItemException {
        Skill attackSkill = skillRepositoryUtil.getSkillBySkillId(storyLevelActionDTO.getAttackSkillId());
        StoryLevelProgress storyLevelProgress = storyLevelProgressRepository.findById(storyLevelActionDTO.getStoryLevelProgressId())
                .orElseThrow(NotFoundException::new);
        List<StoryLevelPokemonDTO> allStoryLevelPokemons = storyLevelProgress.getStoryLevelPokemonList();
        List<Integer> pokemonIndexes = getStoryLevelPokemonIndexes(allStoryLevelPokemons, storyLevelActionDTO.getAttackPlayerPokemonId(), storyLevelActionDTO.getDefensePlayerPokemonId());
        Integer attackPlayerPokemonIndex = pokemonIndexes.get(0), defensePlayerPokemonIndex = pokemonIndexes.get(1);
        StoryLevelPokemonDTO attackStoryLevelPokemon = allStoryLevelPokemons.get(attackPlayerPokemonIndex);
        StoryLevelPokemonDTO defenseStoryLevelPokemon = allStoryLevelPokemons.get(defensePlayerPokemonIndex);
        switch (storyLevelActionDTO.getActionMode()) {
            case NORMAL -> checkNormalActionAvailability(storyLevelActionDTO);
            case ULTIMATE -> checkUltimateActionAvailability(attackStoryLevelPokemon);
            default -> throw new UnavailableItemException();
        }
        useSkill(attackStoryLevelPokemon, attackSkill);
        attackStoryLevelPokemon.setHp(attackStoryLevelPokemon.getHp() + attackSkill.getHeal());
        switch (storyLevelActionDTO.getActionMode()) {
            case NORMAL -> attackStoryLevelPokemon.setNormalAmt(attackStoryLevelPokemon.getNormalAmt() + 1);
            case ULTIMATE -> attackStoryLevelPokemon.setUltimateAmt(attackStoryLevelPokemon.getUltimateAmt() + 1);
            default -> throw new UnavailableItemException();
        }
        defenseStoryLevelPokemon.setHp(Math.max(defenseStoryLevelPokemon.getHp() - attackSkill.getHarm(), 0));
        allStoryLevelPokemons.set(attackPlayerPokemonIndex, attackStoryLevelPokemon);
        allStoryLevelPokemons.set(defensePlayerPokemonIndex, defenseStoryLevelPokemon);
        storyLevelProgress.setStoryLevelPokemonList(allStoryLevelPokemons);
        storyLevelProgressRepository.save(storyLevelProgress);
        storyActionRepository.save(storyActionMapper.storyLevelActionDTOToStoryAction(storyLevelActionDTO));
        updateStory(storyLevelProgress);
    }

    /**
     * Handles using of the skill in the story level move.
     *
     * @param attackStoryLevelPokemon data describing move
     */
    void useSkill(StoryLevelPokemonDTO attackStoryLevelPokemon, Skill attackSkill) throws UnavailableItemException {
        List<SkillDTO> defaultSkills = attackStoryLevelPokemon.getPlayerPokemon().getDefaultSkills()
                .stream()
                .filter(skill -> skill.getId().equals(attackSkill.getId()))
                .toList();
        if (defaultSkills.isEmpty()) {
            List<PlayerSkill> availableSkills = playerSkillRepository.findAllByPlayerIdAndSkillIdAndStatus(attackStoryLevelPokemon.getPlayerPokemon().getPlayerId(), attackSkill.getId(), SkillStatus.NEW);
            if (availableSkills.isEmpty()) {
                throw new UnavailableItemException("Unavailable item chosen");
            }
            PlayerSkill playerSkill = availableSkills.getFirst();
            playerSkill.setStatus(SkillStatus.USED);
            playerSkillRepository.save(playerSkill);
        }
    }

    /**
     * Handles updating status of the story level.
     *
     * @param storyLevelProgress story level progress entity
     */
    void updateStory(StoryLevelProgress storyLevelProgress) throws NotFoundException {
        storyLevelProgress.setStatus(StoryLevelProgressStatus.IN_PROGRESS);
        StoryProgress storyProgress = storyLevelProgress.getStoryProgress();
        storyProgress.setStatus(StoryProgressStatus.IN_PROGRESS);
        List<UUID> playerIds = storyLevelProgress.getStoryLevelPokemonList().stream()
                .filter(storyLevelPokemon -> storyLevelPokemon.getHp() > 0)
                .map(storyLevelPokemon -> storyLevelPokemon.getPlayerPokemon().getPlayerId())
                .distinct()
                .toList();
        if (playerIds.size() == 1) {
            Player winnerPlayer = playerRepositoryUtil.getPlayerByPlayerId(playerIds.getFirst());
            if (!winnerPlayer.getNickname().equals(COMPUTER_NICKNAME)) {
                winnerPlayer.setCoinAmt(winnerPlayer.getCoinAmt() + storyLevelUtil.getStoryLevelCoin(storyLevelProgress.getStoryLevel().getStoryLevelName()));
                winnerPlayer.setScore(winnerPlayer.getScore() + storyLevelUtil.getStoryLevelScore(storyLevelProgress.getStoryLevel().getStoryLevelName()));
                PlayerLevel playerLevel = playerLevelRepository.findFirstByStartScoreLessThanEqualOrderByNumberDesc(winnerPlayer.getScore());
                winnerPlayer.setPlayerLevel(playerLevel);
                playerRepository.save(winnerPlayer);
                List<PlayerPokemonDTO> winnerPlayerPokemons = storyLevelProgress.getStoryLevelPokemonList()
                        .stream()
                        .filter(storyPokemon -> storyPokemon.getHp() > 0 && storyPokemon.getPlayerPokemon().getPlayerId().equals(winnerPlayer.getId()))
                        .map(StoryLevelPokemonDTO::getPlayerPokemon)
                        .toList();
                for (PlayerPokemonDTO playerPokemonDTO : winnerPlayerPokemons) {
                    PlayerPokemon playerPokemon = playerPokemonRepositoryUtil.getPlayerPokemonByPlayerPokemonId(playerPokemonDTO.getId());
                    playerPokemon.setWinAmt(playerPokemon.getWinAmt() + 1);
                    PokemonLevel pokemonLevel = pokemonLevelRepository.findFirstByStartWinAmtLessThanEqualOrderByNumberDesc(playerPokemon.getWinAmt());
                    playerPokemon.setPokemonLevel(pokemonLevel);
                    playerPokemonRepository.save(playerPokemon);
                }
                storyLevelProgress.setStatus(StoryLevelProgressStatus.WIN);
                StoryLevel nextStoryLevel = storyProgressRepositoryUtil.getNextStoryLevel(storyProgress.getId());
                storyProgress.setNextStoryLevel(nextStoryLevel);
                if (nextStoryLevel == null) {
                    storyProgress.setStatus(StoryProgressStatus.WIN);
                }
            }
            else {
                storyLevelProgress.setStatus(StoryLevelProgressStatus.LOOSE);
            }
        }
        storyLevelProgressRepository.save(storyLevelProgress);
        storyProgressRepository.save(storyProgress);
    }

    /**
     * Handles returning info about the story level.
     *
     * @param storyLevelProgressId identifier of the story level progress
     */
    public StoryLevelDataWSDTO getStoryLevelData(UUID storyLevelProgressId) throws NotFoundException {
        StoryLevelProgress storyLevelProgress = storyLevelProgressRepository.findById(storyLevelProgressId)
                .orElseThrow(NotFoundException::new);
        StoryLevelProgressDTO storyLevelProgressDTO = StoryLevelProgressDTO.builder()
                .storyProgressId(storyLevelProgress.getStoryProgress().getId())
                .storyLevelProgressId(storyLevelProgress.getId())
                .levelName(storyLevelProgress.getStoryLevel().getStoryLevelName())
                .status(storyLevelProgress.getStatus())
                .storyLevelPokemonList(storyLevelProgress.getStoryLevelPokemonList())
                .build();
        return StoryLevelDataWSDTO.builder()
                .storyLevelProgress(storyLevelProgressDTO)
                .build();
    }

    private void checkNormalActionAvailability(StoryLevelActionDTO storyLevelActionDTO) throws UnavailableItemException {
        StoryAction lastStoryAction = storyActionRepository
                .findFirstByStoryLevelProgressIdAndAttackPlayerPokemonIdOrderByTimeDesc
                        (storyLevelActionDTO.getStoryLevelProgressId(),
                                storyLevelActionDTO.getAttackPlayerPokemonId());
        if (lastStoryAction != null &&
                lastStoryAction.getTime().plus(lastStoryAction.getAttackSkill().getCooldown(), ChronoUnit.MILLIS).isAfter(LocalDateTime.now())) {
            throw new UnavailableItemException("Unavailable item chosen");
        }
    }

    private void checkUltimateActionAvailability(StoryLevelPokemonDTO storyLevelPokemon) throws UnavailableItemException {
        if (storyLevelPokemon.getNormalAmt() < MIN_NORMAL_ACTIONS_BEFORE_ULTIMATE || storyLevelPokemon.getUltimateAmt() >= MAX_ULTIMATE_ACTIONS) {
            throw new UnavailableItemException("Unavailable item chosen");
        }
    }

    private List<Integer> getStoryLevelPokemonIndexes(List<StoryLevelPokemonDTO> allStoryLevelPokemons, UUID attackPlayerPokemonId, UUID defensePlayerPokemonId) throws NotFoundException, UnavailableItemException {
        Integer attackPlayerPokemonIndex = -1, defensePlayerPokemonIndex = -1;
        for (int i = 0; i < allStoryLevelPokemons.size(); i++) {
            if (allStoryLevelPokemons.get(i).getPlayerPokemon().getId().equals(attackPlayerPokemonId)) {
                attackPlayerPokemonIndex = i;
            }
            if (allStoryLevelPokemons.get(i).getPlayerPokemon().getId().equals(defensePlayerPokemonId)) {
                defensePlayerPokemonIndex = i;
            }
        }
        if (attackPlayerPokemonIndex == -1 || defensePlayerPokemonIndex == -1) {
            throw new NotFoundException();
        }
        if (allStoryLevelPokemons.get(attackPlayerPokemonIndex).getPlayerPokemon().getPlayerId()
                .equals(allStoryLevelPokemons.get(defensePlayerPokemonIndex).getPlayerPokemon().getPlayerId())
                || allStoryLevelPokemons.get(attackPlayerPokemonIndex).getHp() == 0
                || allStoryLevelPokemons.get(defensePlayerPokemonIndex).getHp() == 0) {
            throw new UnavailableItemException();
        }
        return List.of(attackPlayerPokemonIndex, defensePlayerPokemonIndex);
    }

    @Transactional
    public StoryLevelActionDTO createMoveComputer(UUID storyLevelProgressId) throws NotFoundException {
        UUID computerId = playerRepository.findByNickname(COMPUTER_NICKNAME).getId();
        StoryLevelProgress storyLevelProgress = storyLevelProgressRepositoryUtil.getStoryLevelProgressByStoryLevelProgressId(storyLevelProgressId);
        List<StoryLevelPokemonDTO> computerStoryLevelPokemons = storyLevelProgress.getStoryLevelPokemonList()
                .stream()
                .filter(storyPokemon -> storyPokemon.getPlayerPokemon().getPlayerId().equals(computerId) && storyPokemon.getHp() > 0)
                .toList();
        List<StoryLevelPokemonDTO> playerStoryLevelPokemons = storyLevelProgress.getStoryLevelPokemonList()
                .stream()
                .filter(storyPokemon -> !storyPokemon.getPlayerPokemon().getPlayerId().equals(computerId) && storyPokemon.getHp() > 0)
                .toList();
        int computerStoryLevelPokemonIndex = RandomUtil.getRandomInt(0, computerStoryLevelPokemons.size());
        int playerStoryLevelPokemonIndex = RandomUtil.getRandomInt(0, playerStoryLevelPokemons.size());
        return StoryLevelActionDTO.builder()
                .storyLevelProgressId(storyLevelProgressId)
                .attackPlayerPokemonId(computerStoryLevelPokemons.get(computerStoryLevelPokemonIndex).getPlayerPokemon().getId())
                .attackSkillId(computerStoryLevelPokemons.get(computerStoryLevelPokemonIndex).getPlayerPokemon()
                        .getDefaultSkills()
                        .stream()
                        .findFirst()
                        .orElseThrow(NotFoundException::new)
                        .getId())
                .defensePlayerPokemonId(playerStoryLevelPokemons.get(playerStoryLevelPokemonIndex).getPlayerPokemon().getId())
                .actionMode(GameActionMode.NORMAL)
                .build();
    }
}
