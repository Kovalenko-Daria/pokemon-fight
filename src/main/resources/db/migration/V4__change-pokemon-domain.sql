CREATE OR REPLACE FUNCTION add_computer_pokemon(pokemon_name_list pokemonname[])
       RETURNS VOID
       AS $$
       DECLARE
        pokemon_level_first_id UUID;
        computer_id UUID;
        pn pokemonname;
        BEGIN

        SELECT id INTO pokemon_level_first_id FROM pokemon_level WHERE number = 1;
        SELECT id INTO computer_id FROM player WHERE name = 'computer';

          FOREACH pn IN ARRAY pokemon_name_list LOOP
            INSERT INTO player_pokemon(id, name, win_amt, player_id, pokemon_id, pokemon_level_id)
            VALUES (gen_random_uuid(), pn.name, 0, computer_id, pn.pokemon_id, pokemon_level_first_id);
            END LOOP;
        END;
        $$ LANGUAGE plpgsql;


WITH new_pokemon_list AS (
    INSERT INTO pokemon (id, type, price, image_name) VALUES
    (gen_random_uuid(), 'BUG', 300,'12'),
    (gen_random_uuid(), 'DARK', 1000,'491'),
    (gen_random_uuid(), 'DRAGON', 500,'147'),
    (gen_random_uuid(), 'FAIRY', 500,'175'),
    (gen_random_uuid(), 'FIGHTING', 500,'56'),
    (gen_random_uuid(), 'FLYING', 500,'641'),
    (gen_random_uuid(), 'GHOST', 500,'493-ghost'),
    (gen_random_uuid(), 'GROUND', 500,'50'),
    (gen_random_uuid(), 'ICE', 500,'144'),
    (gen_random_uuid(), 'NORMAL', 500,'52'),
    (gen_random_uuid(), 'POISON', 500,'23'),
    (gen_random_uuid(), 'PSYCHIC', 500,'150'),
    (gen_random_uuid(), 'ROCK', 500,'377'),
    (gen_random_uuid(), 'STEEL', 500,'379')
    RETURNING id, type
),
new_skill_list AS (
    INSERT INTO skill (id, name, heal, harm, price, image_name) VALUES
    (gen_random_uuid(), 'Nest ball', 0, 100, 100, 'nest-ball'),
    (gen_random_uuid(), 'Dark stone', 0, 80, 80, 'dark-stone'),
    (gen_random_uuid(), 'Dragon scale', 0, 50, 50, 'dragon-scale'),
    (gen_random_uuid(), 'Sparkling stone', 0, 170, 170, 'sparkling-stone'),
    (gen_random_uuid(), 'Dawn stone', 100, 0, 100, 'dawn-stone'),
    (gen_random_uuid(), 'Sun stone', 0, 100, 100, 'sun-stone'),
    (gen_random_uuid(), 'Dusk stone', 0, 80, 80, 'dusk-stone'),
    (gen_random_uuid(), 'Everstone', 0, 50, 50, 'everstone'),
    (gen_random_uuid(), 'Ice stone', 0, 170, 170, 'ice-stone'),
    (gen_random_uuid(), 'Float stone', 100, 0, 100, 'float-stone'),
    (gen_random_uuid(), 'Dream ball', 0, 100, 100, 'dream-ball'),
    (gen_random_uuid(), 'Smoke ball', 0, 80, 80, 'smoke-ball'),
    (gen_random_uuid(), 'Heat rock', 0, 50, 50, 'heat-rock'),
    (gen_random_uuid(), 'Iron ball', 0, 170, 170, 'iron-ball')
    RETURNING id, name
),
pokemon_default_skills AS (
INSERT INTO default_pokemon_skill (pokemon_id, skill_id)
    SELECT new_pokemon_list.id, new_skill_list.id
    FROM new_pokemon_list
    JOIN (
        VALUES
        ('BUG', 'Nest ball'),
        ('DARK', 'Dark stone'),
        ('DRAGON', 'Dragon scale'),
        ('FAIRY', 'Sparkling stone'),
        ('FIGHTING', 'Dawn stone'),
        ('FLYING', 'Sun stone'),
        ('GHOST', 'Dusk stone'),
        ('GROUND', 'Everstone'),
        ('ICE', 'Ice stone'),
        ('NORMAL', 'Float stone'),
        ('POISON', 'Dream ball'),
        ('PSYCHIC', 'Smoke ball'),
        ('ROCK', 'Heat rock'),
        ('STEEL', 'Iron ball')
    ) AS mapping(type, skill_name) ON new_pokemon_list.type = mapping.type::pokemontype
    JOIN new_skill_list ON new_skill_list.name = mapping.skill_name),
pokemon_data_for_function AS (
SELECT
    CASE WHEN type = 'BUG' THEN 'Butterfree'
    WHEN type = 'DARK' THEN 'Darkrai'
    WHEN type = 'DRAGON' THEN 'Dratini'
    WHEN type = 'FAIRY' THEN 'Togepi'
    WHEN type = 'FIGHTING' THEN 'Mankey'
    WHEN type = 'FLYING' THEN 'Tornadus'
    WHEN type = 'GHOST' THEN 'Arceus'
    WHEN type = 'GROUND' THEN 'Diglett'
    WHEN type = 'ICE' THEN 'Artikuno'
    WHEN type = 'NORMAL' THEN 'Meowth'
    WHEN type = 'POISON' THEN 'Ekans'
    WHEN type = 'PSYCHIC' THEN 'Meowtoo'
    WHEN type = 'ROCK' THEN 'Redgirock'
    WHEN type = 'STEEL' THEN 'Registeel'
    END AS name,
    id AS pokemon_id
FROM new_pokemon_list
    ),
function_call AS (
SELECT add_computer_pokemon(
    ARRAY(
    SELECT ROW(pd.name, pd.pokemon_id)::pokemonname
    FROM pokemon_data_for_function pd))
)
SELECT 'add new pokemons' AS result;