CREATE TYPE pokemontype AS ENUM ('FIRE', 'WATER', 'GRASS', 'ELECTRICITY');
CREATE TYPE transactiontype AS ENUM ('BUY_POKEMON', 'BUY_SKILL', 'RETURN_SKILL');
CREATE TYPE skillstatus AS ENUM ('NEW', 'USED', 'RETURNED');
CREATE TYPE gamestatus AS ENUM ('NEW', 'IN_PROGRESS', 'FINISHED');
CREATE TYPE gametype AS ENUM ('COMPUTER', 'HUMAN');

CREATE TABLE player_level (
    id UUID PRIMARY KEY,
    number INT NOT NULL,
    start_score INT NOT NULL
);

CREATE TABLE player (
    id UUID PRIMARY KEY,
    nickname VARCHAR(50) NOT NULL UNIQUE,
    score INT NOT NULL,
    coin_amt INT NOT NULL,
    player_level_id UUID NOT NULL REFERENCES player_level(id)
);

CREATE TABLE pokemon (
    id UUID PRIMARY KEY,
    type pokemontype NOT NULL,
    price INT NOT NULL,
    image_name VARCHAR(50) NOT NULL
);

CREATE TABLE skill (
    id UUID PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    heal INT NOT NULL,
    harm INT NOT NULL,
    price INT NOT NULL,
    image_name VARCHAR(50) NOT NULL
);

CREATE TABLE default_pokemon_skill (
    pokemon_id UUID NOT NULL REFERENCES pokemon(id),
    skill_id UUID NOT NULL REFERENCES skill(id)
);

CREATE TABLE pokemon_level (
    id UUID PRIMARY KEY,
    number INT NOT NULL,
    start_win_amt INT NOT NULL
);

CREATE TABLE transaction (
    id UUID PRIMARY KEY,
    pay_amt INT NOT NULL,
    type transactiontype NOT NULL
);

CREATE TABLE player_pokemon (
    id UUID PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    win_amt INT NOT NULL,
    player_id UUID REFERENCES player(id),
    pokemon_id UUID NOT NULL REFERENCES pokemon(id),
    pokemon_level_id UUID NOT NULL REFERENCES pokemon_level(id),
    transaction_id UUID REFERENCES transaction(id)
);

CREATE TABLE player_skill (
    id UUID PRIMARY KEY,
    player_id UUID NOT NULL REFERENCES player(id),
    skill_id UUID NOT NULL REFERENCES skill(id),
    buy_transaction_id UUID NOT NULL REFERENCES transaction(id),
    return_transaction_id UUID REFERENCES transaction(id),
    status skillstatus NOT NULL
);

CREATE TABLE game (
    id UUID PRIMARY KEY,
    status gamestatus NOT NULL,
    type gametype NOT NULL,
    winner_player_id UUID REFERENCES player(id)
);

CREATE TABLE game_pokemon (
    id UUID PRIMARY KEY,
    game_id UUID NOT NULL REFERENCES game(id),
    player_pokemon_id UUID NOT NULL REFERENCES player_pokemon(id),
    hp INT NOT NULL
);

CREATE TABLE game_action (
    id UUID PRIMARY KEY,
    game_id UUID NOT NULL REFERENCES game(id),
    attack_game_pokemon_id UUID REFERENCES game_pokemon(id),
    attack_skill_id UUID NOT NULL REFERENCES skill(id),
    defense_game_pokemon_id UUID NOT NULL REFERENCES game_pokemon(id),
    time TIMESTAMP NOT NULL
);
