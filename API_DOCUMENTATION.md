# Pokemon Fight API Documentation

Полная документация по REST API и WebSocket для игры Pokemon Fight.

## 📋 Содержание

- [Обзор](#обзор)
- [REST API](#rest-api)
  - [Игроки](#игроки-player)
  - [Магазин](#магазин-shop)
  - [Игры](#игры-game)
- [WebSocket](#websocket)
- [Модели данных](#модели-данных)
- [Примеры использования](#примеры-использования)

---

## 📖 Обзор

API предоставляет возможности для:
- Регистрации и управления аккаунтами игроков
- Покупки и управления покемонами и навыками
- Создания и участия в боях между покемонами
- Отслеживания статистики и рейтинга игроков

**Базовый URL:** `http://localhost:8080`

---

## 🔌 REST API

### Игроки (Player)

#### Регистрация нового игрока
```http
POST /api/v1/player/register
Content-Type: application/json

{
  "nickname": "string"
}
```

**Ответ:** `201 Created`
```json
{
  "id": "uuid",
  "nickname": "string",
  "score": 0,
  "coinAmt": 1000,
  "playerLevel": 1
}
```

#### Вход в аккаунт
```http
POST /api/v1/player/enter
Content-Type: application/json

{
  "nickname": "string"
}
```

**Ответ:** `200 OK` → `PlayerDTO`

#### Получение информации об игроке
```http
GET /api/v1/player/{playerId}
```

**Ответ:** `200 OK` → `PlayerDTO`

#### Список покемонов игрока
```http
GET /api/v1/player/{playerId}/pokemon
```

**Ответ:** `200 OK` → `PlayerPokemonDTO[]`

#### Изменение имени покемона
```http
PATCH /api/v1/player/pokemon
Content-Type: application/json

{
  "id": "uuid",
  "name": "string"
}
```

**Ответ:** `200 OK` → `PlayerPokemonDTO[]`

#### Список навыков игрока
```http
GET /api/v1/player/{playerId}/skill
```

**Ответ:** `200 OK` → `PlayerSkillDTO[]`

#### Топ игроков
```http
GET /api/v1/player/top?limit=10&offset=0
```

**Параметры:**
- `limit` (optional): количество игроков (по умолчанию 10)
- `offset` (optional): пропуск игроков (по умолчанию 0)

**Ответ:** `200 OK` → `PlayerTopDTO[]`

#### Текущие игры игрока
```http
GET /api/v1/player/{playerId}/game
```

**Ответ:** `200 OK` → `GameDTO[]`

---

### Магазин (Shop)

#### Каталог покемонов
```http
GET /api/v1/shop/buy/pokemon
```

**Ответ:** `200 OK` → `PokemonDTO[]`

#### Покупка покемона
```http
POST /api/v1/shop/buy/pokemon
Content-Type: application/json

{
  "playerId": "uuid",
  "pokemonId": "uuid"
}
```

**Ответ:** `201 Created` → `PlayerPokemonDTO`

**Возможные ошибки:**
- `402 Payment Required` - недостаточно монет
- `404 Not Found` - игрок или покемон не найдены

#### Каталог навыков
```http
GET /api/v1/shop/buy/skill
```

**Ответ:** `200 OK` → `SkillDTO[]`

#### Покупка навыка
```http
POST /api/v1/shop/buy/skill
Content-Type: application/json

{
  "playerId": "uuid",
  "skillId": "uuid",
  "playerPokemonId": "uuid"
}
```

**Ответ:** `201 Created` → `PlayerSkillDTO`

#### Возврат навыка
```http
POST /api/v1/shop/return/skill/{playerSkillId}
```

**Ответ:** `204 No Content`

---

### Игры (Game)

#### Начало игры
```http
POST /api/v1/game/start
Content-Type: application/json

{
  "playerPokemonId": "uuid",
  "gameType": "COMPUTER"
}
```

**Параметры:**
- `playerPokemonId` - ID покемона игрока для боя
- `gameType` - тип игры: `COMPUTER` (против компьютера) или `HUMAN` (против игрока)

**Ответ:** `201 Created`
```json
{
  "id": "uuid",
  "status": "NEW",
  "type": "COMPUTER",
  "winnerPlayerDTO": null
}
```

**Заголовок:** `Location` содержит WebSocket URL для подключения

---

## 🔌 WebSocket

### Подключение

**URL:** `ws://localhost:8080/ws`

**Протокол:** STOMP over WebSocket

### Подписки

#### Получение обновлений игры
```
SUBSCRIBE
destination: /game/update/{gameId}
```

Получает сообщения двух типов:
- `GAME_UPDATE` - обновление состояния игры
- `MOVE` - информация о ходе

### Отправка сообщений

#### Присоединение к игре
```
SEND
destination: /play/game/join/{gameId}
```

#### Ход в игре
```
SEND
destination: /play/game/move/{gameId}
content-type: application/json

{
  "gameId": "uuid",
  "attackGamePokemonId": "uuid",
  "attackSkillId": "uuid",
  "defenseGamePokemonId": "uuid"
}
```

**Важно:** Используйте `gamePokemonId` (ID покемона в игре), а не `playerPokemonId` (ID покемона в базе).

---

## 📊 Модели данных

### PlayerDTO
| Поле | Тип | Описание |
|------|-----|----------|
| id | UUID | Уникальный идентификатор |
| nickname | String | Никнейм игрока |
| score | Integer | Очки игрока |
| coinAmt | Integer | Количество монет |
| playerLevel | Integer | Уровень игрока |

### PokemonDTO
| Поле | Тип | Описание |
|------|-----|----------|
| id | UUID | Уникальный идентификатор |
| pokemonType | Enum | Тип: `FIRE`, `WATER`, `GRASS` |
| price | Integer | Стоимость |
| imageName | String | Название изображения |

### SkillDTO
| Поле | Тип | Описание |
|------|-----|----------|
| id | UUID | Уникальный идентификатор |
| name | String | Название навыка |
| heal | Integer | Количество лечения |
| harm | Integer | Количество урона |
| price | Integer | Стоимость |
| imageName | String | Название изображения |

### GameDTO
| Поле | Тип | Описание |
|------|-----|----------|
| id | UUID | Уникальный идентификатор |
| status | Enum | Статус: `NEW`, `IN_PROGRESS`, `FINISHED` |
| type | Enum | Тип: `COMPUTER`, `HUMAN` |
| winnerPlayerDTO | PlayerDTO | Победитель (если игра завершена) |

### GameActionDTO
| Поле | Тип | Описание |
|------|-----|----------|
| gameId | UUID | ID игры |
| attackGamePokemonId | UUID | ID атакующего покемона **в игре** |
| attackSkillId | UUID | ID используемого навыка |
| defenseGamePokemonId | UUID | ID защищающегося покемона **в игре** |

---

## 💡 Примеры использования

### 1. Регистрация и начало игры

```bash
# Регистрация нового игрока
curl -X POST http://localhost:8080/api/v1/player/register \
  -H "Content-Type: application/json" \
  -d '{"nickname": "AshKetchum"}'

# Получение списка покемонов магазина
curl http://localhost:8080/api/v1/shop/buy/pokemon

# Покупка покемона
curl -X POST http://localhost:8080/api/v1/shop/buy/pokemon \
  -H "Content-Type: application/json" \
  -d '{"playerId": "uuid", "pokemonId": "uuid"}'

# Начало игры
curl -X POST http://localhost:8080/api/v1/game/start \
  -H "Content-Type: application/json" \
  -d '{"playerPokemonId": "uuid", "gameType": "COMPUTER"}'
```

### 2. WebSocket подключение (JavaScript)

```javascript
const client = new StompJs.Client({
  brokerURL: 'ws://localhost:8080/ws'
});

client.onConnect = () => {
  // Подписка на обновления игры
  client.subscribe('/game/update/' + gameId, (message) => {
    const data = JSON.parse(message.body);
    console.log('Game update:', data);
  });
  
  // Присоединение к игре
  client.send('/play/game/join/' + gameId, {});
  
  // Ход в игре
  client.send('/play/game/move/' + gameId, {}, JSON.stringify({
    gameId: gameId,
    attackGamePokemonId: 'uuid',
    attackSkillId: 'uuid',
    defenseGamePokemonId: 'uuid'
  }));
};

client.activate();
```

---

## 🔧 Swagger UI

Для интерактивной документации откройте:
```
http://localhost:8080/swagger-ui.html
```

Или используйте файл `openapi.yaml` с любым совместимым инструментом:
- Swagger Editor
- Redoc
- Stoplight Studio

---

## 📝 Примечания

1. **ID покемонов:** В боях используйте `gamePokemonId`, а не `playerPokemonId`
2. **Аутентификация:** В текущей версии используется простой `playerId`
3. **Валидация:** Все запросы проходят валидацию, при ошибках возвращается `400 Bad Request`
