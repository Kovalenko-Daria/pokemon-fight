package ru.kovalenko.pokemon_fight.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.GameAction;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.mappers.SkillMapper;
import ru.kovalenko.pokemon_fight.model.GameActionDTO;
import ru.kovalenko.pokemon_fight.model.GameActionWSDTO;
import ru.kovalenko.pokemon_fight.repositories.*;

@Component
@RequiredArgsConstructor
public class GameActionUtil {

    private final GameRepositoryUtil gameRepositoryUtil;
    private final PlayerPokemonRepositoryUtil playerPokemonRepositoryUtil;

    private final SkillRepositoryUtil skillRepositoryUtil;
    private final SkillMapper skillMapper;

    public GameAction gameActionDTOToGameAction(GameActionDTO gameActionDTO) throws NotFoundException {
        if (gameActionDTO == null) {
            return null;
        }
        return GameAction.builder()
                .attackSkill(skillRepositoryUtil.getSkillBySkillId(gameActionDTO.getAttackSkillId()))
                .attackPokemon(playerPokemonRepositoryUtil.getPlayerPokemonByPlayerPokemonId(gameActionDTO.getAttackPlayerPokemonId()))
                .defensePokemon(playerPokemonRepositoryUtil.getPlayerPokemonByPlayerPokemonId(gameActionDTO.getDefensePlayerPokemonId()))
                .game(gameRepositoryUtil.getGameByGameId(gameActionDTO.getGameId()))
                .build();
    }

    public GameActionWSDTO gameActionDTOToWSDTO(GameActionDTO gameActionDTO) throws NotFoundException {
        return GameActionWSDTO.builder()
                .attackPlayerPokemonId(gameActionDTO.getAttackPlayerPokemonId())
                .attackSkill(skillMapper.skillToSkillDTO(skillRepositoryUtil.getSkillBySkillId(gameActionDTO.getAttackSkillId())))
                .defensePlayerPokemonId(gameActionDTO.getDefensePlayerPokemonId())
                .build();
    }
}
