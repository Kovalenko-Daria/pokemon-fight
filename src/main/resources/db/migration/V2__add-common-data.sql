INSERT INTO player_level (id, number, start_score) VALUES
(gen_random_uuid(), 1, 0),
(gen_random_uuid(), 2, 1000),
(gen_random_uuid(), 3, 2000),
(gen_random_uuid(), 4, 3000),
(gen_random_uuid(), 5, 4000);

INSERT INTO player (id, nickname, score, coin_amt, player_level_id) VALUES
(gen_random_uuid(), 'computer', 0, 0, (SELECT id FROM player_level WHERE number = 1));

INSERT INTO pokemon (id, type, price, image_name) VALUES
(gen_random_uuid(), 'FIRE', 500,'4'),
(gen_random_uuid(), 'WATER', 300, '7'),
(gen_random_uuid(), 'GRASS', 0, '1'),
(gen_random_uuid(), 'ELECTRICITY', 1000, '25');

INSERT INTO skill (id, name, heal, harm, price, image_name) VALUES
(gen_random_uuid(), 'Fire stone', 0, 100, 100, 'fire-stone'),
(gen_random_uuid(), 'Water stone', 0, 100, 100, 'water-stone'),
(gen_random_uuid(), 'Leaf stone', 0, 100, 100, 'leaf-stone'),
(gen_random_uuid(), 'Thunder stone', 0, 100, 100, 'thunder-stone'),
(gen_random_uuid(), 'Heal ball', 100, 0, 100, 'heal-ball');

INSERT INTO default_pokemon_skill (pokemon_id, skill_id) VALUES
((SELECT id FROM pokemon WHERE type = 'FIRE'), (SELECT id FROM skill WHERE name = 'Fire stone')),
((SELECT id FROM pokemon WHERE type = 'WATER'), (SELECT id FROM skill WHERE name = 'Water stone')),
((SELECT id FROM pokemon WHERE type = 'GRASS'), (SELECT id FROM skill WHERE name = 'Leaf stone')),
((SELECT id FROM pokemon WHERE type = 'ELECTRICITY'), (SELECT id FROM skill WHERE name = 'Thunder stone'));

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

