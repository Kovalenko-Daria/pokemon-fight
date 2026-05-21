ALTER TABLE game
ADD COLUMN size INTEGER NOT NULL DEFAULT 1,
ADD COLUMN game_pokemon_list JSONB NOT NULL DEFAULT '[]';

WITH game_pokemon_aggregate AS (
    SELECT jsonb_agg(jsonb_build_object('hp', hp,
                                        'ultimateAmt;', 0,
                                        'normalAmt', normal_amt,
                                        'playerPokemon', jsonb_build_object('id', id,
                                                                            'name', name,
                                                                            'playerId', player_id,
                                                                            'pokemonId', pokemon_id,
                                                                            'pokemonType', pokemon_type,
                                                                            'pokemonLevel', pokemon_level,
                                                                            'defaultSkills', default_skills))) as game_pokemon_list, game_id FROM
        (SELECT game_pokemon.player_pokemon_id as id,
                player_pokemon.name,
                player_pokemon.player_id,
                player_pokemon.pokemon_id,
                pokemon.type as pokemon_type,
                pokemon_level.number as pokemon_level,
                pokemon.image_name as image_name,
                game_pokemon.hp,
                s.default_skills as default_skills,
                game.id as game_id,
                ga.normal_amt as normal_amt
         FROM game
                  JOIN game_pokemon ON game.id=game_pokemon.game_id
                  JOIN player_pokemon ON game_pokemon.player_pokemon_id = player_pokemon.id
                  JOIN pokemon on player_pokemon.pokemon_id = pokemon.id
                  JOIN pokemon_level ON player_pokemon.pokemon_level_id = pokemon_level.id
                  JOIN (SELECT jsonb_agg(jsonb_build_object('id', skill.id,
                                                            'name', skill.name,
                                                            'heal', skill.heal,
                                                            'harm', skill.harm,
                                                            'price', skill.price,
                                                            'cooldown', skill.cooldown,
                                                            'imageName', skill.image_name)) as default_skills, pokemon_id FROM default_pokemon_skill
                                                            JOIN skill ON skill.id = default_pokemon_skill.skill_id
                        GROUP BY pokemon_id) s ON s.pokemon_id = pokemon.id
                  JOIN (SELECT COUNT(*) as normal_amt, attack_game_pokemon_id
                        FROM game_action
                        GROUP BY attack_game_pokemon_id) ga ON ga.attack_game_pokemon_id = game_pokemon.id) t
    GROUP BY t.game_id
),
    game_pokemon_update AS (
        UPDATE game
        SET game_pokemon_list = game_pokemon_aggregate.game_pokemon_list
        FROM game_pokemon_aggregate
        WHERE game.id = game_pokemon_aggregate.game_id
    )
SELECT 'update game_pokemon_list' AS result;

CREATE TABLE game_player(
    id UUID PRIMARY KEY,
    game_id UUID NOT NULL REFERENCES game(id),
    player_id UUID NOT NULL REFERENCES player(id)
);

INSERT INTO game_player (game_id, player_id)
SELECT DISTINCT game_pokemon.game_id, player_pokemon.player_id
FROM game_pokemon JOIN player_pokemon ON game_pokemon.player_pokemon_id = player_pokemon.id;

ALTER TABLE game_action
ADD COLUMN attack_player_pokemon_id UUID REFERENCES player_pokemon(id),
ADD COLUMN defense_player_pokemon_id UUID REFERENCES player_pokemon(id);

UPDATE game_action
SET attack_player_pokemon_id = game_pokemon.player_pokemon_id
FROM game_pokemon
WHERE game_pokemon.id = game_action.attack_game_pokemon_id;

UPDATE game_action
SET defense_player_pokemon_id = game_pokemon.player_pokemon_id
FROM game_pokemon
WHERE game_pokemon.id = game_action.defense_game_pokemon_id;