ALTER TABLE game
ADD COLUMN size INTEGER NOT NULL DEFAULT 1,
ADD COLUMN game_pokemon_list JSONB NOT NULL DEFAULT '[]';

WITH game_pokemon_aggregate AS (
    SELECT jsonb_agg(to_jsonb(t)) as game_pokemon_list, id FROM
        (SELECT game_pokemon.player_pokemon_id,
                player_pokemon.player_id,
                game_pokemon.hp,
                player_pokemon.name,
                pokemon.type,
                pokemon.image_name,
                game.id
         FROM game
                  JOIN game_pokemon ON game.id=game_pokemon.game_id
                  JOIN player_pokemon ON game_pokemon.player_pokemon_id = player_pokemon.id
                  JOIN pokemon on player_pokemon.pokemon_id = pokemon.id) t
    GROUP BY t.id
),
    game_pokemon_update AS (
        UPDATE game
        SET game_pokemon_list = game_pokemon_aggregate.game_pokemon_list
        FROM game_pokemon_aggregate
        WHERE game.id = game_pokemon_aggregate.id
    )
SELECT 'update game_pokemon_list' AS result;

CREATE TABLE game_player(
    game_id UUID NOT NULL REFERENCES game(id),
    player_id UUID NOT NULL REFERENCES player(id),
    ultimate_amt INT NOT NULL DEFAULT 0,
    PRIMARY KEY (game_id, player_id)
);