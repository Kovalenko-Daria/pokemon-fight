INSERT INTO player_level (id, number, start_score) VALUES
(gen_random_uuid(), 1, 0),
(gen_random_uuid(), 2, 1000),
(gen_random_uuid(), 3, 2000),
(gen_random_uuid(), 4, 3000),
(gen_random_uuid(), 5, 4000);

INSERT INTO player (id, nickname, score, coin_amt, player_level_id) VALUES
(gen_random_uuid(), 'computer', 0, 0, (SELECT id FROM player_level WHERE number = 1));

INSERT INTO pokemon (id, type, price) VALUES
(gen_random_uuid(), 'FIRE', 500),
(gen_random_uuid(), 'WATER', 300),
(gen_random_uuid(), 'GRASS', 0),
(gen_random_uuid(), 'ELECTRICITY', 1000);

INSERT INTO skill (id, name, heal, harm, price) VALUES
(gen_random_uuid(), 'Fireball', 0, 100, 100),
(gen_random_uuid(), 'Waterfall', 0, 100, 100),
(gen_random_uuid(), 'Leaf Blade', 0, 100, 100),
(gen_random_uuid(), 'Thunderbolt', 0, 100, 100),
(gen_random_uuid(), 'Heal', 100, 0, 100);

INSERT INTO default_pokemon_skill (pokemon_id, skill_id) VALUES
((SELECT id FROM pokemon WHERE type = 'FIRE'), (SELECT id FROM skill WHERE name = 'Fireball')),
((SELECT id FROM pokemon WHERE type = 'WATER'), (SELECT id FROM skill WHERE name = 'Waterfall')),
((SELECT id FROM pokemon WHERE type = 'GRASS'), (SELECT id FROM skill WHERE name = 'Leaf Blade')),
((SELECT id FROM pokemon WHERE type = 'ELECTRICITY'), (SELECT id FROM skill WHERE name = 'Thunderbolt'));

INSERT INTO pokemon_level (id, number, start_win_amt) VALUES
(gen_random_uuid(), 1, 0),
(gen_random_uuid(), 2, 5),
(gen_random_uuid(), 3, 10),
(gen_random_uuid(), 4, 15),
(gen_random_uuid(), 5, 20);

INSERT INTO player_pokemon (id, name, win_amt, player_id, pokemon_id, pokemon_level_id) VALUES
(gen_random_uuid(), 'Pikachu', 0, (SELECT id FROM player WHERE nickname = 'computer'), (SELECT id FROM pokemon WHERE type = 'ELECTRICITY'), (SELECT id FROM pokemon_level WHERE number = 1)),
(gen_random_uuid(), 'Bulbasaur', 0, (SELECT id FROM player WHERE nickname = 'computer'), (SELECT id FROM pokemon WHERE type = 'GRASS'), (SELECT id FROM pokemon_level WHERE number = 1)),
(gen_random_uuid(), 'Charmander',0, (SELECT id FROM player WHERE nickname = 'computer'), (SELECT id FROM pokemon WHERE type = 'FIRE'), (SELECT id FROM pokemon_level WHERE number = 1)),
(gen_random_uuid(), 'Squirtle',0, (SELECT id FROM player WHERE nickname = 'computer'), (SELECT id FROM pokemon WHERE type = 'WATER'), (SELECT id FROM pokemon_level WHERE number = 1));

