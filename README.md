# Битва покемонов
## База данных

```mermaid
erDiagram
    PLAYER {
        uuid id PK
        varchar(50) nickname
        int score
        int coin_amt
        uuid level_id FK
    }
    PLAYER_LEVEL {
        uuid id PK
        int number
        int start_score
    }
    POKEMON {
        uuid id PK
        enum type
        int price 
    }
    SKILL {
        uuid id PK
        varchar(50) name
        int heal
        int harm
        int price
    }
    DEFAULT_POKEMON_SKILL {
        uuid pokemon_id FK
        uuid skill_id FK
    }
    POKEMON_LEVEL {
        uuid id PK
        int number
        int start_win_amt
    }
    PLAYER_POKEMON {
        uuid id PK
        varchar(50) name
        uuid pokemon_level_id FK
        uuid player_id FK
        uuid pokemon_id FK
        uuid transaction_id FK
    }
    PLAYER_SKILL {
        uuid player_id FK
        uuid skill_id FK  
        uuid TRANSACTION_id FK
        uuid return_transaction_id FK
        enum status      
    }
    TRANSACTION {
        uuid id PK
        int pay_amt
        enum type
    }
    GAME {
        uuid id PK
        enum status
        enum type
        uuid winner_player_id FK     
    }
    GAME_ACTION {
        uuid game_id FK
        uuid attack_game_pokemon_id FK
        uuid attack_skill_id FK
        uuid defense_game_pokemon_id FK
        timestamp time     
    }
    GAME_POKEMON {
        uuid id PK
        uuid game_id FK
        uuid player_pokemon_id FK
        int hp
    }
    GAME ||--o{ GAME_ACTION : "consists of"
    PLAYER o|--o{ GAME : wins
    GAME_POKEMON ||--o{ GAME_ACTION : "attacks in"
    GAME_POKEMON ||--o{ GAME_ACTION : "defenses in"
    SKILL ||--o{ GAME_ACTION : "is used in"
    GAME ||--|{ GAME_POKEMON: "is played by"
    PLAYER_POKEMON ||--o{ GAME_POKEMON : participates
    PLAYER_LEVEL ||--o{ PLAYER : "assigned to"
    PLAYER ||--|{ PLAYER_POKEMON : has
    POKEMON ||--o{ PLAYER_POKEMON : "belongs to"
    PLAYER_POKEMON |o--o| TRANSACTION : "bought by"
    POKEMON_LEVEL ||--o{ PLAYER_POKEMON : "assigned to"
    PLAYER_SKILL |o--o| TRANSACTION : "bought by"
    PLAYER_SKILL |o--o| TRANSACTION : "returned by"
    PLAYER ||--o{ PLAYER_SKILL : has
    SKILL ||--o{ PLAYER_SKILL : "belongs to"
    POKEMON ||--|{ DEFAULT_POKEMON_SKILL : has
    SKILL ||--o{ DEFAULT_POKEMON_SKILL : "belongs to"

```

## API

## Диаграмма входа

## Диаграмма игры
