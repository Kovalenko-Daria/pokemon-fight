# 🎮 Pokemon Fight

**Pokemon Fight** — это веб-приложение для пошаговых боёв между покемонами. Игра позволяет пользователям регистрироваться, собирать коллекцию покемонов, изучать навыки и сражаться против компьютера в захватывающих битвах.

## 📖 О проекте

Проект представляет собой игровую платформу, где игроки могут:
- Создавать аккаунты и отслеживать свой прогресс
- Покупать новых покемонов различных типов (Огонь, Вода, Трава, Электричество)
- Приобретать и использовать навыки в боях
- Сражаться против компьютера в пошаговом режиме
- Зарабатывать монеты и повышать уровень игрока и покемонов
- Отслеживать рейтинг других игроков

### 👥 Разработка

| Компонент | Автор |
|-----------|-------|
| **Backend** | Разработано человеком (da.d.kovalenko) |
| **Frontend** | Полностью сгенерировано AI агентом |

---

## 🛠 Технологии

### Backend
- **Java 17+** — основной язык программирования
- **Spring Boot 3** — фреймворк для создания REST API и WebSocket
- **Spring Data JPA** — работа с базой данных
- **Spring WebSocket (STOMP)** — реальное время для обновлений игры
- **Flyway** — миграции базы данных
- **PostgreSQL** — основная СУБД
- **H2** — база данных для тестирования
- **Lombok** — уменьшение шаблонного кода
- **Jackson** — сериализация JSON
- **MapStruct** — маппинг DTO
- **JUnit 5 + Mockito** — тестирование

### Frontend
- **React** — UI библиотека
- **TypeScript** — типизированный JavaScript
- **WebSocket API** — подключение к игровому серверу
- **CSS3** — стилизация интерфейса

### Инструменты
- **Maven** — сборка проекта
- **Git** — контроль версий
- **OpenAPI 3.0** — документация API

---

## 📐 API Спецификация

Проект использует **OpenAPI 3.0** для документирования REST API и WebSocket эндпоинтов.

### Файлы спецификации

| Файл | Описание |
|------|----------|
| [`openapi.yaml`](./openapi.yaml) | Полная OpenAPI 3.0 спецификация всех эндпоинтов |
| [`API_DOCUMENTATION.md`](./API_DOCUMENTATION.md) | Документация API на русском языке с примерами |

### Использование

#### 1. Просмотр в Swagger UI (если подключён springdoc)
```
http://localhost:8080/swagger-ui.html
```

#### 2. Валидация спецификации
```bash
npm install -g @swagger-api/cli
swagger-cli validate openapi.yaml
```

#### 3. Генерация клиента
```bash
# TypeScript клиент
npx @openapitools/openapi-generator-cli generate \
  -i openapi.yaml \
  -g typescript-axios \
  -o ./pokemon-client

# Java клиент
npx @openapitools/openapi-generator-cli generate \
  -i openapi.yaml \
  -g java \
  -o ./pokemon-client
```

#### 4. Онлайн редакторы
- [Swagger Editor](https://editor.swagger.io/) — загрузите `openapi.yaml` для просмотра и редактирования
- [Stoplight Studio](https://stoplight.io/studio/) — визуальное редактирование спецификации

---

## 📊 ERD (Entity Relationship Diagram)

```mermaid
erDiagram
    PLAYER_LEVEL ||--o{ PLAYER : "assigned to"
    PLAYER ||--|{ PLAYER_POKEMON : "owns"
    PLAYER ||--o{ PLAYER_SKILL : "owns"
    PLAYER ||--o{ GAME : "participates in"
    POKEMON ||--o{ PLAYER_POKEMON : "belongs to"
    POKEMON ||--|{ DEFAULT_POKEMON_SKILL : "has"
    POKEMON_LEVEL ||--o{ PLAYER_POKEMON : "assigned to"
    SKILL ||--o{ PLAYER_SKILL : "belongs to"
    SKILL ||--o{ DEFAULT_POKEMON_SKILL : "belongs to"
    SKILL ||--o{ GAME_ACTION : "used in"
    TRANSACTION ||--o{ PLAYER_POKEMON : "purchased by"
    TRANSACTION ||--o{ PLAYER_SKILL : "purchased by"
    TRANSACTION ||--o{ PLAYER_SKILL : "returned by"
    GAME ||--|{ GAME_POKEMON : "contains"
    GAME ||--o{ GAME_ACTION : "records"
    GAME_POKEMON ||--o{ GAME_ACTION : "attacks in"
    GAME_POKEMON ||--o{ GAME_ACTION : "defends in"
    PLAYER_POKEMON ||--o{ GAME_POKEMON : "participates as"
    PLAYER_SKILL ||--o{ GAME_ACTION : "used by"

    PLAYER_LEVEL {
        uuid id PK
        int number UK
        int start_score
    }
    
    PLAYER {
        uuid id PK
        varchar(50) nickname UK
        int score
        int coin_amt
        uuid player_level_id FK
    }
    
    POKEMON {
        uuid id PK
        pokemontype type
        int price
        varchar(50) image_name
    }
    
    SKILL {
        uuid id PK
        varchar(50) name
        int heal
        int harm
        int price
        varchar(50) image_name
    }
    
    DEFAULT_POKEMON_SKILL {
        uuid pokemon_id PK,FK
        uuid skill_id PK,FK
    }
    
    POKEMON_LEVEL {
        uuid id PK
        int number UK
        int start_win_amt
    }
    
    TRANSACTION {
        uuid id PK
        int pay_amt
        transactiontype type
    }
    
    PLAYER_POKEMON {
        uuid id PK
        varchar(50) name
        int win_amt
        uuid player_id FK
        uuid pokemon_id FK
        uuid pokemon_level_id FK
        uuid transaction_id FK
    }
    
    PLAYER_SKILL {
        uuid id PK
        uuid player_id FK
        uuid skill_id FK
        uuid buy_transaction_id FK
        uuid return_transaction_id FK
        skillstatus status
    }
    
    GAME {
        uuid id PK
        gamestatus status
        gametype type
        uuid winner_player_id FK
    }
    
    GAME_POKEMON {
        uuid id PK
        uuid game_id FK
        uuid player_pokemon_id FK
        int hp
    }
    
    GAME_ACTION {
        uuid id PK
        uuid game_id FK
        uuid attack_game_pokemon_id FK
        uuid attack_skill_id FK
        uuid defense_game_pokemon_id FK
        timestamp time
    }
```

### Типы данных

| Тип | Значения |
|-----|----------|
| `pokemontype` | `FIRE`, `WATER`, `GRASS`, `ELECTRICITY` |
| `transactiontype` | `BUY_POKEMON`, `BUY_SKILL`, `RETURN_SKILL` |
| `skillstatus` | `NEW`, `USED`, `RETURNED` |
| `gamestatus` | `NEW`, `IN_PROGRESS`, `FINISHED` |
| `gametype` | `COMPUTER`, `HUMAN` |

---

## 📋 User Stories и Sequence Diagrams

### 1. Вход в личный кабинет

Я, как пользователь, могу зайти в личный кабинет, чтобы играть под своим именем.

```mermaid
sequenceDiagram
    participant U as Пользователь
    participant FE as Frontend
    participant BE as Backend API
    participant DB as Database

    U->>FE: Ввод никнейма
    FE->>BE: POST /api/v1/player/enter
    BE->>DB: SELECT * FROM player WHERE nickname = ?
    alt Игрок найден
        DB-->>BE: Данные игрока
        BE-->>FE: PlayerDTO (200 OK)
        FE-->>U: Отображение личного кабинета
    else Игрок не найден
        DB-->>BE: Пустой результат
        BE-->>FE: 404 Not Found
        FE-->>U: Сообщение об ошибке
    end
```

---

### 2. Просмотр рейтинга игроков

Я, как пользователь, могу просматривать рейтинг игроков, чтобы знать статус других игроков.

```mermaid
sequenceDiagram
    participant U as Пользователь
    participant FE as Frontend
    participant BE as Backend API
    participant DB as Database

    U->>FE: Нажатие "Рейтинг"
    FE->>BE: GET /api/v1/player/top?limit=10&offset=0
    BE->>DB: SELECT * FROM player ORDER BY score DESC LIMIT ? OFFSET ?
    DB-->>BE: Список игроков
    BE-->>FE: PlayerTopDTO[] (200 OK)
    FE-->>U: Таблица рейтинга
```

---

### 3. Покупка покемона

Я, как пользователь, могу покупать покемонов, чтобы иметь особых покемонов.

```mermaid
sequenceDiagram
    participant U as Пользователь
    participant FE as Frontend
    participant BE as Backend API
    participant DB as Database

    U->>FE: Нажатие "Купить покемона"
    FE->>BE: GET /api/v1/shop/buy/pokemon
    BE->>DB: SELECT * FROM pokemon
    DB-->>BE: Список покемонов
    BE-->>FE: PokemonDTO[] (200 OK)
    FE-->>U: Каталог покемонов
    
    U->>FE: Выбор покемона + Подтверждение
    FE->>BE: POST /api/v1/shop/buy/pokemon
    BE->>DB: BEGIN TRANSACTION
    BE->>DB: SELECT coin_amt FROM player WHERE id = ?
    alt Достаточно монет
        DB-->>BE: Баланс
        BE->>DB: INSERT INTO transaction (...)
        BE->>DB: INSERT INTO player_pokemon (...)
        BE->>DB: UPDATE player SET coin_amt = coin_amt - ?
        DB-->>BE: COMMIT
        BE-->>FE: PlayerPokemonDTO (201 Created)
        FE-->>U: Покемон добавлен в коллекцию
    else Недостаточно монет
        DB-->>BE: Баланс
        BE-->>FE: 402 Payment Required
        FE-->>U: Сообщение о недостатке монет
    end
```

---

### 4. Покупка навыка

Я, как пользователь, могу покупать навыки, чтобы использовать их в боях.

```mermaid
sequenceDiagram
    participant U as Пользователь
    participant FE as Frontend
    participant BE as Backend API
    participant DB as Database

    U->>FE: Нажатие "Купить навык"
    FE->>BE: GET /api/v1/shop/buy/skill
    BE->>DB: SELECT * FROM skill
    DB-->>BE: Список навыков
    BE-->>FE: SkillDTO[] (200 OK)
    FE-->>U: Каталог навыков
    
    U->>FE: Выбор навыка + Выбор покемона + Подтверждение
    FE->>BE: POST /api/v1/shop/buy/skill
    BE->>DB: BEGIN TRANSACTION
    BE->>DB: SELECT coin_amt FROM player WHERE id = ?
    alt Достаточно монет
        DB-->>BE: Баланс
        BE->>DB: INSERT INTO transaction (...)
        BE->>DB: INSERT INTO player_skill (...)
        BE->>DB: UPDATE player SET coin_amt = coin_amt - ?
        DB-->>BE: COMMIT
        BE-->>FE: PlayerSkillDTO (201 Created)
        FE-->>U: Навык добавлен
    else Недостаточно монет
        DB-->>BE: Баланс
        BE-->>FE: 402 Payment Required
        FE-->>U: Сообщение о недостатке монет
    end
```

---

### 5. Возврат навыка

Я, как пользователь, могу возвращать навыки, чтобы возвращать монетки.

```mermaid
sequenceDiagram
    participant U as Пользователь
    participant FE as Frontend
    participant BE as Backend API
    participant DB as Database

    U->>FE: Нажатие "Вернуть навык"
    FE->>BE: POST /api/v1/shop/return/skill/{playerSkillId}
    BE->>DB: BEGIN TRANSACTION
    BE->>DB: SELECT * FROM player_skill WHERE id = ?
    alt Навык существует и не возвращён
        DB-->>BE: Данные навыка
        BE->>DB: SELECT price FROM skill WHERE id = ?
        DB-->>BE: Стоимость навыка
        BE->>DB: INSERT INTO transaction (type='RETURN_SKILL', ...)
        BE->>DB: UPDATE player_skill SET status='RETURNED', return_transaction_id=?
        BE->>DB: UPDATE player SET coin_amt = coin_amt + ?
        DB-->>BE: COMMIT
        BE-->>FE: 204 No Content
        FE-->>U: Монеты возвращены
    else Навык не найден или уже возвращён
        DB-->>BE: Пусто / status='RETURNED'
        BE-->>FE: 404 Not Found
        FE-->>U: Сообщение об ошибке
    end
```

---

### 6. Выбор покемона для игры с компьютером

Я, как пользователь, могу выбрать покемона, чтобы играть в игру с компьютером.

```mermaid
sequenceDiagram
    participant U as Пользователь
    participant FE as Frontend
    participant BE as Backend API
    participant DB as Database

    U->>FE: Нажатие "Начать игру"
    FE->>BE: GET /api/v1/player/{playerId}/pokemon
    BE->>DB: SELECT * FROM player_pokemon WHERE player_id = ?
    DB-->>BE: Список покемонов игрока
    BE-->>FE: PlayerPokemonDTO[] (200 OK)
    FE-->>U: Выбор покемона
    
    U->>FE: Выбор покемона + Подтверждение
    FE->>BE: POST /api/v1/game/start
    BE->>DB: BEGIN TRANSACTION
    BE->>DB: INSERT INTO game (status='NEW', type='COMPUTER', ...)
    BE->>DB: INSERT INTO game_pokemon (player's pokemon, hp=1000)
    BE->>DB: INSERT INTO game_pokemon (computer's pokemon, hp=1000)
    DB-->>BE: COMMIT
    BE-->>FE: GameDTO + Location header (201 Created)
    FE-->>U: Подключение к WebSocket
    FE->>FE: ws://localhost:8080/ws
    FE->>FE: SUBSCRIBE /game/update/{gameId}
```

---

### 7. Игра с компьютером

Я, как пользователь, могу играть с компьютером и обыгрывать его, чтобы зарабатывать монеты, увеличивать уровень себя и покемона, и увеличивать свой рейтинг.

```mermaid
sequenceDiagram
    participant U as Пользователь
    participant FE as Frontend
    participant BE as Backend API
    participant WS as WebSocket
    participant DB as Database

    U->>FE: Выбор навыка + Нажатие "Атаковать"
    FE->>WS: SEND /play/game/move/{gameId}
    WS->>BE: Обработка хода
    
    BE->>DB: INSERT INTO game_action (...)
    BE->>DB: UPDATE game_pokemon SET hp = hp - ? WHERE id = ?
    BE->>DB: SELECT * FROM game_pokemon WHERE game_id = ?
    
    alt Противник жив
        DB-->>BE: HP > 0
        BE->>BE: Ход компьютера (AI логика)
        BE->>DB: INSERT INTO game_action (computer move)
        BE->>DB: UPDATE game_pokemon SET hp = hp - ? WHERE id = ?
    else Противник побеждён
        DB-->>BE: HP <= 0
        BE->>DB: UPDATE game SET status='FINISHED', winner_player_id=?
        BE->>DB: UPDATE player SET score=?, coin_amt=?, player_level_id=?
        BE->>DB: UPDATE player_pokemon SET win_amt=?, pokemon_level_id=?
    end
    
    BE->>WS: MESSAGE /game/update/{gameId}
    WS-->>FE: GAME_UPDATE / MOVE
    FE-->>U: Обновление состояния игры
    
    alt Игра завершена
        FE-->>U: Показ результата + Награды
    else Игра продолжается
        U->>FE: Следующий ход
    end
```

---

### 8. Выход из игры с сохранением

Я, как пользователь, могу выйти из игры, чтобы продолжить ее позже.

```mermaid
sequenceDiagram
    participant U as Пользователь
    participant FE as Frontend
    participant BE as Backend API
    participant DB as Database

    U->>FE: Нажатие "Выйти из игры"
    FE->>WS: DISCONNECT
    
    Note over BE,DB: Состояние игры уже сохранено в БД
    
    BE->>DB: UPDATE game SET status='IN_PROGRESS' WHERE id = ?
    DB-->>BE: OK
    
    BE-->>FE: 200 OK
    FE-->>U: Сообщение "Игра сохранена"
    
    Note over U,DB: При возвращении:
    U->>FE: Нажатие "Продолжить игру"
    FE->>BE: GET /api/v1/player/{playerId}/game
    BE->>DB: SELECT * FROM game WHERE status='IN_PROGRESS'
    BE->>DB: SELECT * FROM game_pokemon WHERE game_id = ?
    BE->>DB: SELECT * FROM game_action WHERE game_id = ?
    DB-->>BE: Данные игры
    BE-->>FE: GameDTO + состояние
    FE-->>U: Восстановление состояния игры
```

---

## 📚 Документация

- [REST API документация](./API_DOCUMENTATION.md)
- [OpenAPI спецификация](./openapi.yaml)

## 🚀 Быстрый старт

### Требования
- Java 17+
- Maven 3.8+
- PostgreSQL 14+

### Запуск

```bash
# Клонирование репозитория
git clone <repository-url>
cd pokemon-fight

# Настройка базы данных
# Создайте БД 'pokemon_fight' и настройте application.properties

# Сборка и запуск
./mvnw spring-boot:run

# Приложение доступно на http://localhost:8080
```

### Тесты

```bash
# Запуск всех тестов
./mvnw test

# Запуск конкретного теста
./mvnw test -Dtest=GameWSControllerTest
```

---

## 📝 Лицензия

Учебный проект для изучения Spring Boot и WebSocket.
