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
    public GameAction gameActionDTOToGameAction(GameActionDTO gameActionDTO) throws NotFoundException {
        if (gameActionDTO == null) {
            return null;
        }
        return GameAction.builder()
                .attackSkill(skillRepository.findById(gameActionDTO.getAttackSkillId())
                        .orElseThrow(NotFoundException::new))
                .attackPokemon(gamePokemonRepository.findById(gameActionDTO.getAttackGamePokemonId())
                        .orElseThrow(NotFoundException::new))
                .defensePokemon(gamePokemonRepository.findById(gameActionDTO.getDefenseGamePokemonId())
                        .orElseThrow(NotFoundException::new))
                .game(gameRepository.findById(gameActionDTO.getGameId())
                        .orElseThrow(NotFoundException::new))
                .build();
    }

    @Override
    public GameActionWSDTO gameActionDTOToWSDTO(GameActionDTO gameActionDTO) throws NotFoundException {
        return GameActionWSDTO.builder()
                .attackGamePokemonId(gameActionDTO.getAttackGamePokemonId())
                .attackSkill(skillMapper.skillToSkillDTO(skillRepository.findById(gameActionDTO.getAttackSkillId()).orElseThrow(NotFoundException::new)))
                .defenseGamePokemonId(gameActionDTO.getDefenseGamePokemonId())
                .build();
    }
}
