CREATE TYPE storystatus AS ENUM ('NEW', 'IN_PROGRESS', 'WIN', 'LOOSE');
CREATE TYPE storylevelstatus AS ENUM ('NEW', 'IN_PROGRESS', 'WIN', 'LOOSE');

CREATE TABLE story (
    id UUID PRIMARY KEY,
    story_name VARCHAR(50) NOT NULL,
    version INT NOT NULL DEFAULT 0,
    availability BOOLEAN NOT NULL DEFAULT TRUE,
    story_level_list UUID[],
    hash_sum VARCHAR(64) NOT NULL,
    CONSTRAINT unique_story UNIQUE (story_name, version)
);

CREATE TABLE story_level (
   id UUID PRIMARY KEY,
   story_level_name VARCHAR(50) NOT NULL,
   hash_sum VARCHAR(64) NOT NULL,
   story_pokemon_list UUID[],
   CONSTRAINT unique_story_level UNIQUE (story_level_name)
);

CREATE TABLE story_progress (
    id UUID PRIMARY KEY,
    status storystatus NOT NULL,
    next_story_level_id UUID REFERENCES story_level(id),
    player_id UUID REFERENCES player(id),
    story_id UUID REFERENCES story(id),
    player_pokemon_list UUID[]
);

CREATE TABLE story_level_progress (
    id UUID PRIMARY KEY,
    story_progress_id UUID NOT NULL REFERENCES story_progress(id),
    story_level_id UUID NOT NULL REFERENCES story_level(id),
    status storylevelstatus NOT NULL,
    story_level_pokemon_list JSONB NOT NULL DEFAULT '[]'
);

CREATE TABLE story_action (
    id UUID PRIMARY KEY,
    story_level_progress_id UUID REFERENCES story_level_progress(id),
    attack_player_pokemon_id UUID REFERENCES player_pokemon(id),
    attack_skill_id UUID REFERENCES skill(id),
    defense_player_pokemon_id UUID REFERENCES player_pokemon(id),
    time TIMESTAMP NOT NULL
);

ALTER TABLE player_pokemon
ADD COLUMN story_flg BOOLEAN DEFAULT false;