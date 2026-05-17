CREATE TABLE pokemon_transaction (
     id UUID PRIMARY KEY,
     pokemon_id UUID NOT NULL REFERENCES pokemon(id),
     player_id UUID NOT NULL REFERENCES player(id),
     pay_amt INT NOT NULL,
     type transactiontype NOT NULL
);

INSERT INTO pokemon_transaction (id, pokemon_id, player_id, pay_amt, type)
SELECT player_pokemon.transaction_id, player_pokemon.pokemon_id, player_pokemon.player_id, transaction.pay_amt, transaction.type
FROM player_pokemon JOIN transaction ON player_pokemon.transaction_id = transaction.id;

CREATE TABLE skill_transaction (
     id UUID PRIMARY KEY,
     skill_id UUID NOT NULL REFERENCES skill(id),
     player_id UUID NOT NULL REFERENCES player(id),
     pay_amt INT NOT NULL,
     type transactiontype NOT NULL
);

INSERT INTO skill_transaction (id, skill_id, player_id, pay_amt, type)
SELECT player_skill.buy_transaction_id, player_skill.skill_id, player_skill.player_id, transaction.pay_amt, transaction.type
FROM player_skill JOIN transaction ON player_skill.buy_transaction_id = transaction.id;

INSERT INTO skill_transaction (id, skill_id, player_id, pay_amt, type)
SELECT player_skill.return_transaction_id, player_skill.skill_id, player_skill.player_id, transaction.pay_amt, transaction.type
FROM player_skill JOIN transaction ON player_skill.return_transaction_id = transaction.id;

ALTER TABLE player_pokemon
ADD COLUMN pokemon_transaction_id UUID REFERENCES pokemon_transaction(id);

UPDATE player_pokemon
SET pokemon_transaction_id = transaction_id;

ALTER TABLE player_skill
ADD COLUMN buy_skill_transaction_id UUID NOT NULL REFERENCES skill_transaction(id),
ADD COLUMN return_skill_transaction_id UUID REFERENCES skill_transaction(id);

UPDATE player_skill
SET buy_skill_transaction_id = buy_transaction_id,
    return_skill_transaction_id = return_transaction_id;
