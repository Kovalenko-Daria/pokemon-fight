package ru.kovalenko.pokemon_fight.mappers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.GameAction;
import ru.kovalenko.pokemon_fight.exceptions.NotFoundException;
import ru.kovalenko.pokemon_fight.model.GameActionDTO;
import ru.kovalenko.pokemon_fight.model.GameActionWSDTO;
import ru.kovalenko.pokemon_fight.repositories.GamePokemonRepository;
import ru.kovalenko.pokemon_fight.repositories.GameRepository;
import ru.kovalenko.pokemon_fight.repositories.SkillRepository;

@Component
@RequiredArgsConstructor
public class GameActionMapperImpl implements GameActionMapper {

    private final GameRepository gameRepository;
    private final GamePokemonRepository gamePokemonRepository;

    private final SkillRepository skillRepository;
    private final SkillMapper skillMapper;

    @Override
    public GameAction gameActionDTOToGameAction(GameActionDTO gameActionDTO) {
        if (gameActionDTO == null) {
            return null;
        }
        GameAction gameAction = new GameAction();
        gameAction.setAttackSkill(skillRepository.findById(gameActionDTO.getAttackSkillId()).orElseThrow(NotFoundException::new));
        gameAction.setAttackPokemon(gamePokemonRepository.findById(gameActionDTO.getAttackGamePokemonId())
                .orElseThrow(NotFoundException::new));
        gameAction.setDefensePokemon(gamePokemonRepository.findById(gameActionDTO.getDefenseGamePokemonId())
                .orElseThrow(NotFoundException::new));
        gameAction.setGame(gameRepository.findById(gameActionDTO.getGameId())
                .orElseThrow(NotFoundException::new));
        return gameAction;
    }

    @Override
    public GameActionDTO gameActionToGameActionDTO(GameAction gameAction) {
        if (gameAction == null) {
            return null;
        }
        GameActionDTO gameActionDTO = new GameActionDTO();
        gameActionDTO.setGameId(gameAction.getGame().getId());
        gameActionDTO.setAttackGamePokemonId(gameAction.getAttackPokemon().getId());
        gameActionDTO.setAttackSkillId(gameAction.getAttackSkill().getId());
        gameActionDTO.setDefenseGamePokemonId(gameAction.getDefensePokemon().getId());
        return gameActionDTO;
    }

    @Override
    public GameActionWSDTO gameActionDTOToWSDTO(GameActionDTO gameActionDTO) {
        return GameActionWSDTO.builder()
                .attackGamePokemonId(gameActionDTO.getAttackGamePokemonId())
                .attackSkill(skillMapper.skillToSkillDTO(skillRepository.findById(gameActionDTO.getAttackSkillId()).orElseThrow(NotFoundException::new)))
                .defenseGamePokemonId(gameActionDTO.getDefenseGamePokemonId())
                .build();
    }
}
