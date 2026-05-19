ALTER TABLE player_pokemon
DROP COLUMN transaction_id;

ALTER TABLE player_skill
DROP COLUMN buy_transaction_id,
DROP COLUMN return_transaction_id;

DROP TABLE transaction;

ALTER TABLE game_action
DROP COLUMN attack_game_pokemon_id,
DROP COLUMN defense_game_pokemon_id;

DROP TABLE game_pokemon;