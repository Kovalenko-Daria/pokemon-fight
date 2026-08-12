// Конфигурация API
const API_BASE_URL = 'http://localhost:8080/api/v1';

// Конфигурация WebSocket
const GAME_WS_CONTROLLER = {
    JOIN_GAME_PATH: '/game/join/{gameId}',
    MOVE_GAME_PATH: '/game/move/{gameId}',
    GAME_UPDATE_PATH: '/game/update/',
    APP_PREFIX: '/play'  // Префикс для отправки сообщений на сервер (из WebSocketConfig)
};

// Типы сообщений от сервера
const GameMessageType = {
    MOVE: 'MOVE',           // Действие игрока/компьютера
    GAME_MOVE: 'GAME_MOVE', // Действие игрока/компьютера (альтернативный формат)
    GAME_UPDATE: 'GAME_UPDATE',  // Обновление состояния игры
    STORY_LEVEL_MOVE: 'STORY_LEVEL_MOVE',   // Действие в story-режиме
    STORY_LEVEL_UPDATE: 'STORY_LEVEL_UPDATE' // Обновление состояния story-режима
};

// Состояние приложения
const AppState = {
    player: null,           // Полный объект игрока
    pokemons: [],           // Покемоны игрока (кэшируются из API)
    skills: [],             // Скиллы игрока (кэшируются из API)
    shopPokemons: [],       // Покемоны в магазине
    shopSkills: [],         // Скиллы в магазине

    // Состояние игры
    gameId: null,
    gameData: null,
    stompClient: null,      // STOMP клиент для WebSocket
    playerPokemonId: null,  // ID покемона игрока (не в игре)
    playerGamePokemonId: null,  // ID покемона игрока в игре
    enemyGamePokemonId: null,
    playerSkills: [],       // Скиллы для битвы (default + owned)
    currentBattlePokemon: null,  // Текущий покемон в бою
    isPlayerTurn: true,     // Флаг хода игрока
    activeAnimations: 0,     // Счётчик активных анимаций
    
    // Новое состояние для выбора размерности и покемонов
    gameSize: null,         // Выбранный размер игры (1, 2, 3, 4)
    selectedPokemonIds: [],  // Выбранные playerPokemon.id для битвы
    wsLocationHeader: null,  // Location header из ответа /game/start
    playerGamePokemons: [],  // Список покемонов игрока в игре (gamePokemon объекты)
    enemyGamePokemons: [],   // Список покемонов противника в игре (gamePokemon объекты)
    pokemonSelectContext: 'битвы',  // Контекст выбора покемонов: 'битвы' или 'истории'
    
    // Состояние для выбора в бою
    selectedPlayerGamePokemonId: null,  // Выбранный gamePokemon.id игрока
    selectedEnemyGamePokemonId: null,   // Выбранный gamePokemon.id соперника
    availableSkills: [],     // Доступные скиллы для текущего покемона
    isSelectingTarget: false, // Флаг выбора цели (после выбора своего покемона)

    // Отслеживание начального HP для покемонов в бою
    pokemonMaxHp: {},        // pokemonMaxHp[pokemonId] = начальное HP

    // Состояние для story режима
    storyProgressId: null,   // ID прогресса истории
    storyLevelData: null,    // Данные текущего уровня истории
    storyCharacters: [],     // Персонажи текущего уровня
    currentCharacterIndex: 0, // Текущий индекс персонажа

    // Отслеживание атак для ULTIMATE режима
    lastAttackTime: {},      // lastAttackTime[pokemonId] = timestamp последней атаки
    lastAttackCooldown: {},   // lastAttackCooldown[pokemonId] = cooldown последней атаки
    pendingSkillCooldown: null // Временное хранение cooldown до подтверждения атаки
};

// DOM элементы
const elements = {
    authPage: document.getElementById('auth-page'),
    dashboardPage: document.getElementById('dashboard-page'),
    loginForm: document.getElementById('login-form'),
    registerForm: document.getElementById('register-form'),
    tabBtns: document.querySelectorAll('.tab-btn'),
    loginNickname: document.getElementById('login-nickname'),
    registerNickname: document.getElementById('register-nickname'),
    loginBtn: document.getElementById('login-btn'),
    registerBtn: document.getElementById('register-btn'),
    loginError: document.getElementById('login-error'),
    registerError: document.getElementById('register-error'),
    logoutBtn: document.getElementById('logout-btn'),
    playerNickname: document.getElementById('player-nickname'),
    
    // Статистика игрока
    playerLevel: document.getElementById('player-level'),
    playerScore: document.getElementById('player-score'),
    playerCoins: document.getElementById('player-coins'),
    
    // Навигация
    navBtns: document.querySelectorAll('.nav-btn'),
    dashboardContent: document.getElementById('dashboard-content'),
    gamesPage: document.getElementById('games-page'),
    storiesPage: document.getElementById('stories-page'),
    shopPage: document.getElementById('shop-page'),
    topPage: document.getElementById('top-page'),

    // Магазин
    shopTabBtns: document.querySelectorAll('.shop-tab-btn'),
    shopPokemonTab: document.getElementById('shop-pokemon'),
    shopSkillTab: document.getElementById('shop-skill'),
    shopPokemonOwned: document.getElementById('shop-pokemon-owned'),
    shopPokemonBuy: document.getElementById('shop-pokemon-buy'),
    shopSkillOwned: document.getElementById('shop-skill-owned'),
    shopSkillBuy: document.getElementById('shop-skill-buy'),

    // Топ игроков
    topPlayersContainer: document.getElementById('top-players'),

    // Игры
    currentGamesContainer: document.getElementById('current-games'),

    // Истории
    currentStoriesContainer: document.getElementById('current-stories'),

    // Модальное окно
    pokemonModal: document.getElementById('pokemon-modal'),
    modalCloseBtn: document.getElementById('modal-close-btn'),
    modalSaveBtn: document.getElementById('modal-save-btn'),
    modalPokemonImg: document.getElementById('modal-pokemon-img'),
    modalPokemonName: document.getElementById('modal-pokemon-name'),
    modalPokemonType: document.getElementById('modal-pokemon-type'),
    modalPokemonLevel: document.getElementById('modal-pokemon-level'),
    modalPokemonWins: document.getElementById('modal-pokemon-wins'),

    // Модальное окно возврата
    returnModal: document.getElementById('return-modal'),
    returnModalCloseBtn: document.getElementById('return-modal-close-btn'),
    returnCancelBtn: document.getElementById('return-cancel-btn'),
    returnConfirmBtn: document.getElementById('return-confirm-btn'),
    returnSkillInfo: document.getElementById('return-skill-info'),
    
    // Страница игры
    gamePage: document.getElementById('game-page'),
    gameExitBtn: document.getElementById('game-exit-btn'),
    gameStatusText: document.getElementById('game-status-text'),

    // Страница story-игры
    storyGamePage: document.getElementById('story-game-page'),
    storyGameExitBtn: document.getElementById('story-game-exit-btn'),
    storyGameStatusText: document.getElementById('story-game-status-text'),
    storyBattleBg: document.getElementById('story-battle-bg'),
    storyEnemyPokemonsContainer: document.getElementById('story-enemy-pokemons-container'),
    storyPlayerPokemonsContainer: document.getElementById('story-player-pokemons-container'),
    storyBattleSkills: document.getElementById('story-battle-skills'),
    storySkillsHint: document.getElementById('story-skills-hint'),
    storyBattleLog: document.getElementById('story-battle-log'),
    
    // Новые элементы для N×N битвы
    enemyPokemonsContainer: document.getElementById('enemy-pokemons-container'),
    playerPokemonsContainer: document.getElementById('player-pokemons-container'),
    skillsHint: document.getElementById('skills-hint'),
    
    // Старые элементы для обратной совместимости (удалены из HTML, но оставим для безопасности)
    enemyPokemonImg: document.getElementById('enemy-pokemon-img'),
    enemyPokemonName: document.getElementById('enemy-pokemon-name'),
    enemyHpBar: document.getElementById('enemy-hp-bar'),
    enemyHpText: document.getElementById('enemy-hp-text'),
    playerPokemonImg: document.getElementById('player-pokemon-img'),
    playerPokemonName: document.getElementById('player-pokemon-name'),
    playerHpBar: document.getElementById('player-hp-bar'),
    playerHpText: document.getElementById('player-hp-text'),
    battleSkills: document.getElementById('battle-skills'),
    battleLog: document.getElementById('battle-log'),
    
    // Модальное окно выбора покемона
    pokemonSelectModal: document.getElementById('pokemon-select-modal'),
    pokemonSelectCloseBtn: document.getElementById('pokemon-select-close-btn'),
    pokemonSelectList: document.getElementById('pokemon-select-list'),
    pokemonSelectInfo: document.getElementById('pokemon-select-info'),
    pokemonSelectError: document.getElementById('pokemon-select-error'),
    pokemonSelectConfirmBtn: document.getElementById('pokemon-select-confirm-btn'),

    // Модальное окно выбора размерности игры
    gameSizeModal: document.getElementById('game-size-modal'),
    gameSizeCloseBtn: document.getElementById('game-size-close-btn'),
    gameSizeList: document.getElementById('game-size-list'),

    // Модальное окно выбора истории
    storySelectModal: document.getElementById('story-select-modal'),
    storySelectCloseBtn: document.getElementById('story-select-close-btn'),
    storySelectList: document.getElementById('story-select-list'),

    // Модальные окна победы/поражения
    victoryModal: document.getElementById('victory-modal'),
    victoryOkBtn: document.getElementById('victory-ok-btn'),
    defeatModal: document.getElementById('defeat-modal'),
    defeatOkBtn: document.getElementById('defeat-ok-btn')
};

// Инициализация при загрузке
document.addEventListener('DOMContentLoaded', () => {
    loadPlayerFromStorage();
    initEventListeners();
    
    if (AppState.player) {
        showDashboard();
        loadPlayerData();
    } else {
        showAuthPage();
    }
});

// Показываем главную страницу, скрываем магазин при загрузке
function showDashboard() {
    elements.authPage.classList.add('hidden');
    elements.dashboardPage.classList.remove('hidden');
    elements.playerNickname.textContent = AppState.player.nickname;
    // Убеждаемся, что главная страница активна, а магазин скрыт
    elements.dashboardContent.classList.add('active');
    elements.shopPage.classList.remove('active');

    // Добавляем обработчик кнопки "Назад" в браузере
    window.addEventListener('popstate', handleBrowserBack);
}

// Обработчик кнопки "Назад" в браузере
function handleBrowserBack(event) {
    console.log('Browser back button pressed');
    // Если мы на странице игры - отключаем WebSocket
    if (!elements.gamePage.classList.contains('hidden')) {
        disconnectFromGame();
    }
}

// Инициализация обработчиков событий
function initEventListeners() {
    // Переключение вкладок авторизации
    elements.tabBtns.forEach(btn => {
        btn.addEventListener('click', () => switchTab(btn.dataset.tab));
    });
    
    // Кнопка входа
    elements.loginBtn.addEventListener('click', handleLogin);
    
    // Кнопка регистрации
    elements.registerBtn.addEventListener('click', handleRegister);
    
    // Кнопка выхода
    elements.logoutBtn.addEventListener('click', handleLogout);
    
    // Навигация
    elements.navBtns.forEach(btn => {
        btn.addEventListener('click', () => switchPage(btn.dataset.page));
    });
    
    // Вкладки магазина
    elements.shopTabBtns.forEach(btn => {
        btn.addEventListener('click', () => switchShopTab(btn.dataset.shopTab));
    });
    
    // Модальное окно
    elements.modalCloseBtn.addEventListener('click', () => closeModal());
    elements.pokemonModal.querySelector('.modal-overlay').addEventListener('click', () => closeModal());
    elements.modalSaveBtn.addEventListener('click', savePokemonName);
    
    // Модальное окно возврата
    elements.returnModalCloseBtn.addEventListener('click', () => closeReturnModal());
    elements.returnModal.querySelector('.modal-overlay').addEventListener('click', () => closeReturnModal());
    elements.returnCancelBtn.addEventListener('click', () => closeReturnModal());
    elements.returnConfirmBtn.addEventListener('click', confirmReturnSkill);
    
    // Игра - выбор покемона
    elements.pokemonSelectCloseBtn.addEventListener('click', () => closePokemonSelectModal());
    elements.pokemonSelectModal.querySelector('.modal-overlay').addEventListener('click', () => closePokemonSelectModal());
    elements.pokemonSelectConfirmBtn.addEventListener('click', confirmPokemonSelectionAndStartGame);

    // Модальное окно выбора размерности
    elements.gameSizeCloseBtn.addEventListener('click', () => closeGameSizeModal());
    elements.gameSizeModal.querySelector('.modal-overlay').addEventListener('click', () => closeGameSizeModal());

    // Модальное окно выбора истории
    elements.storySelectCloseBtn.addEventListener('click', () => closeStorySelectModal());
    elements.storySelectModal.querySelector('.modal-overlay').addEventListener('click', () => closeStorySelectModal());

    // Игра - выход
    elements.gameExitBtn.addEventListener('click', () => exitGame());
    elements.storyGameExitBtn.addEventListener('click', () => exitStoryGame());

    // Модальные окна победы/поражения для story-уровней
    elements.victoryOkBtn.addEventListener('click', async () => {
        console.log('=== Victory OK clicked ===');
        console.log('  lastStoryLevelStatus:', AppState.lastStoryLevelStatus);
        console.log('  storyProgressId:', AppState.storyProgressId);

        if (AppState.lastStoryLevelStatus === 'WIN' && AppState.storyProgressId) {
            console.log('Victory OK - calling loadStoryNextLevel with storyProgressId:', AppState.storyProgressId);
            // Закрываем модальное окно победы ПЕРЕД вызовом nextLevel
            closeResultModal();
            await loadStoryNextLevel(AppState.storyProgressId);
        } else if (!AppState.storyProgressId) {
            console.error('ERROR: storyProgressId is null!');
            closeResultModal();
        }
    });

    elements.defeatOkBtn.addEventListener('click', async () => {
        console.log('Defeat OK clicked');
        console.log('  lastStoryLevelStatus:', AppState.lastStoryLevelStatus);
        console.log('  storyProgressId:', AppState.storyProgressId);

        if (AppState.lastStoryLevelStatus === 'LOOSE' && AppState.storyProgressId) {
            console.log('Defeat OK clicked - retrying same level');
            // При поражении - просто закрываем модальное окно и показываем выбор покемонов заново
            closeResultModal();
            // Можно реализовать рестарт того же уровня
        } else {
            closeResultModal();
        }
    });
    
    // Обработка Enter в полях ввода
    elements.loginNickname.addEventListener('keypress', (e) => {
        if (e.key === 'Enter') handleLogin();
    });
    
    elements.registerNickname.addEventListener('keypress', (e) => {
        if (e.key === 'Enter') handleRegister();
    });
}

// Переключение вкладок авторизации
function switchTab(tab) {
    elements.tabBtns.forEach(btn => btn.classList.remove('active'));
    document.querySelector(`[data-tab="${tab}"]`).classList.add('active');
    
    elements.loginForm.classList.remove('active');
    elements.registerForm.classList.remove('active');
    
    if (tab === 'login') {
        elements.loginForm.classList.add('active');
    } else {
        elements.registerForm.classList.add('active');
    }
    
    hideError(elements.loginError);
    hideError(elements.registerError);
}

// Переключение страниц
function switchPage(page) {
    elements.navBtns.forEach(btn => btn.classList.remove('active'));
    document.querySelector(`[data-page="${page}"]`).classList.add('active');

    // Скрываем все страницы
    elements.dashboardContent.classList.remove('active');
    elements.gamesPage.classList.remove('active');
    elements.storiesPage.classList.remove('active');
    elements.shopPage.classList.remove('active');
    elements.topPage.classList.remove('active');

    if (page === 'dashboard') {
        elements.dashboardContent.classList.add('active');
    } else if (page === 'games') {
        elements.gamesPage.classList.add('active');
        // Загружаем текущие игры
        loadCurrentGames();
    } else if (page === 'stories') {
        elements.storiesPage.classList.add('active');
        // Загружаем текущие истории
        loadCurrentStories();
    } else if (page === 'shop') {
        elements.shopPage.classList.add('active');
        // Загружаем данные магазина КАЖДЫЙ раз при входе (для актуальности данных)
        loadShopData();
    } else if (page === 'top') {
        elements.topPage.classList.add('active');
        loadTopPlayers();
    }
}

// Переключение вкладок магазина
function switchShopTab(tab) {
    elements.shopTabBtns.forEach(btn => btn.classList.remove('active'));
    document.querySelector(`[data-shop-tab="${tab}"]`).classList.add('active');

    elements.shopPokemonTab.classList.remove('active');
    elements.shopSkillTab.classList.remove('active');

    if (tab === 'pokemon') {
        elements.shopPokemonTab.classList.add('active');
    } else {
        elements.shopSkillTab.classList.add('active');
    }

    // Перерисовываем данные при переключении вкладки
    renderShopData();
}

// Обработка входа
async function handleLogin() {
    const nickname = elements.loginNickname.value.trim();
    
    if (!nickname) {
        showError(elements.loginError, 'Введите никнейм');
        return;
    }
    
    setLoading(elements.loginBtn, true);
    hideError(elements.loginError);
    
    try {
        const response = await fetch(`${API_BASE_URL}/player/enter`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ nickname })
        });
        
        if (response.status === 200) {
            const data = await response.json();
            savePlayerToStorage(data);
            showDashboard();
            loadPlayerData();
        } else {
            const errorData = await response.json().catch(() => ({}));
            showError(elements.loginError, errorData.message || 'Игрок не найден');
        }
    } catch (error) {
        console.error('Login error:', error);
        showError(elements.loginError, 'Ошибка подключения к серверу');
    } finally {
        setLoading(elements.loginBtn, false);
    }
}

// Обработка регистрации
async function handleRegister() {
    const nickname = elements.registerNickname.value.trim();
    
    if (!nickname) {
        showError(elements.registerError, 'Введите никнейм');
        return;
    }
    
    setLoading(elements.registerBtn, true);
    hideError(elements.registerError);
    
    try {
        const response = await fetch(`${API_BASE_URL}/player/register`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ nickname })
        });
        
        if (response.status === 201) {
            const data = await response.json();
            savePlayerToStorage(data);
            showDashboard();
            loadPlayerData();
        } else {
            const errorData = await response.json().catch(() => ({}));
            showError(elements.registerError, errorData.message || 'Ошибка регистрации');
        }
    } catch (error) {
        console.error('Register error:', error);
        showError(elements.registerError, 'Ошибка подключения к серверу');
    } finally {
        setLoading(elements.registerBtn, false);
    }
}

// Загрузка данных игрока (pokemons и skills)
async function loadPlayerData() {
    if (!AppState.player || !AppState.player.id) return;
    
    try {
        const [pokemonsRes, skillsRes] = await Promise.all([
            fetch(`${API_BASE_URL}/player/${AppState.player.id}/pokemon`),
            fetch(`${API_BASE_URL}/player/${AppState.player.id}/skill`)
        ]);
        
        if (pokemonsRes.ok) {
            AppState.pokemons = await pokemonsRes.json();
        }
        
        if (skillsRes.ok) {
            AppState.skills = await skillsRes.json();
        }
        
        renderPlayerData();
    } catch (error) {
        console.error('Error loading player data:', error);
    }
}

// Загрузка данных магазина
async function loadShopData() {
    if (!AppState.player || !AppState.player.id) return;

    try {
        // Загружаем ВСЕ данные параллельно:
        // 1. Каталог покемонов для покупки
        // 2. Каталог скиллов для покупки
        // 3. Приобретённые покемоны игрока
        // 4. Приобретённые скиллы игрока
        const [pokemonBuyRes, skillBuyRes, pokemonOwnedRes, skillOwnedRes] = await Promise.all([
            fetch(`${API_BASE_URL}/shop/buy/pokemon`),
            fetch(`${API_BASE_URL}/shop/buy/skill`),
            fetch(`${API_BASE_URL}/player/${AppState.player.id}/pokemon`),
            fetch(`${API_BASE_URL}/player/${AppState.player.id}/skill`)
        ]);

        // Каталог для покупки
        if (pokemonBuyRes.ok) {
            AppState.shopPokemons = await pokemonBuyRes.json();
        }

        if (skillBuyRes.ok) {
            AppState.shopSkills = await skillBuyRes.json();
        }

        // Приобретённые игроком
        if (pokemonOwnedRes.ok) {
            AppState.pokemons = await pokemonOwnedRes.json();
        }

        if (skillOwnedRes.ok) {
            AppState.skills = await skillOwnedRes.json();
        }

        // Перерисовываем магазин с актуальными данными
        renderShopData();
    } catch (error) {
        console.error('Error loading shop data:', error);
    }
}

// Загрузка топа игроков
async function loadTopPlayers() {
    try {
        const response = await fetch(`${API_BASE_URL}/player/top`);
        if (response.ok) {
            const topPlayers = await response.json();
            renderTopPlayers(topPlayers);
        }
    } catch (error) {
        console.error('Error loading top players:', error);
    }
}

// Загрузка текущих игр
async function loadCurrentGames() {
    if (!AppState.player || !AppState.player.id) return;

    try {
        const response = await fetch(`${API_BASE_URL}/player/${AppState.player.id}/game`);
        if (response.ok) {
            const games = await response.json();
            renderCurrentGames(games);
        }
    } catch (error) {
        console.error('Error loading current games:', error);
    }
}

// Загрузка текущих историй
async function loadCurrentStories() {
    if (!AppState.player || !AppState.player.id) return;

    try {
        const response = await fetch(`${API_BASE_URL}/player/${AppState.player.id}/story`);
        if (response.ok) {
            const stories = await response.json();
            renderCurrentStories(stories);
        }
    } catch (error) {
        console.error('Error loading current stories:', error);
    }
}

// Отображение текущих игр
function renderCurrentGames(games) {
    elements.currentGamesContainer.innerHTML = '';

    if (!games || games.length === 0) {
        elements.currentGamesContainer.innerHTML = '<div class="empty-state">Нет активных игр</div>';
        return;
    }

    games.forEach(game => {
        const card = document.createElement('div');
        card.className = 'game-card';
        card.style.cursor = 'pointer';

        const statusText = game.status === 'NEW' ? 'Ожидание боя' :
                          game.status === 'IN_PROGRESS' ? 'Бой идет' :
                          game.status === 'FINISHED' ? 'Игра завершена' : game.status;

        const typeText = game.type === 'PVE' || game.type === 'COMPUTER' ? 'Игрок vs Компьютер' :
                        game.type === 'PVP' || game.type === 'HUMAN' ? 'Игрок vs Игрок' : game.type;

        const winnerText = game.winnerPlayerDTO ?
            `🏆 Победитель: ${game.winnerPlayerDTO.nickname}` : '';

        card.innerHTML = `
            <div class="game-status game-status-${game.status}">${statusText}</div>
            <div class="game-type">${typeText}</div>
            ${winnerText ? `<div class="game-winner">${winnerText}</div>` : ''}
            <div class="game-id">ID: ${game.id}</div>
        `;

        // Добавляем обработчик клика для присоединения к игре
        if (game.status !== 'FINISHED') {
            card.addEventListener('click', () => {
                joinGame(game.id);
            });
        }

        elements.currentGamesContainer.appendChild(card);
    });
}

// Отображение текущих историй
function renderCurrentStories(stories) {
    elements.currentStoriesContainer.innerHTML = '';

    if (!stories || stories.length === 0) {
        elements.currentStoriesContainer.innerHTML = '<div class="empty-state">Нет активных историй</div>';
        return;
    }

    stories.forEach(story => {
        const card = document.createElement('div');
        card.className = 'story-card';
        card.style.cursor = 'pointer';

        // Определяем статус на основе storyLevelProgress
        const hasProgress = story.storyLevelProgress && story.storyLevelProgress.storyLevelProgressId;
        const statusText = story.status === 'COMPLETED' ? 'Завершена' :
                          hasProgress ? 'В процессе' : 'Новая история';

        // Используем viewStoryName для отображения названия истории
        const storyName = story.viewStoryName || story.storyName || story.name || 'История';

        card.innerHTML = `
            <div class="story-status story-status-${story.status}">${statusText}</div>
            <div class="story-name">${storyName}</div>
            <div class="story-id">ID: ${story.id}</div>
        `;

        // Добавляем обработчик клика для присоединения к истории
        if (story.status !== 'COMPLETED') {
            card.addEventListener('click', () => {
                handleStoryCardClick(story);
            });
        }

        elements.currentStoriesContainer.appendChild(card);
    });
}

// Отображение топа игроков
function renderTopPlayers(players) {
    elements.topPlayersContainer.innerHTML = '';
    
    if (!players || players.length === 0) {
        elements.topPlayersContainer.innerHTML = '<div class="empty-state">Пока нет игроков</div>';
        return;
    }
    
    players.forEach((player, index) => {
        const card = document.createElement('div');
        card.className = 'top-player-card';
        
        const rank = index + 1;
        const rankIcon = rank === 1 ? '🥇' : rank === 2 ? '🥈' : rank === 3 ? '🥉' : `#${rank}`;
        
        card.innerHTML = `
            <div class="top-rank">${rankIcon}</div>
            <div class="top-player-info">
                <div class="top-player-nickname">${player.nickname || 'Unknown'}</div>
                <div class="top-player-stats">
                    <div class="top-stat">
                        <span>⭐</span>
                        <span>Ур. ${player.playerLevel || 1}</span>
                    </div>
                    <div class="top-stat">
                        <span>🏆</span>
                        <span>${player.score || 0}</span>
                    </div>
                </div>
            </div>
        `;
        
        elements.topPlayersContainer.appendChild(card);
    });
}

// Отображение данных игрока
function renderPlayerData() {
    // Обновление статистики
    if (AppState.player) {
        elements.playerLevel.textContent = AppState.player.playerLevel || 1;
        elements.playerScore.textContent = AppState.player.score || 0;
        elements.playerCoins.textContent = AppState.player.coinAmt || 0;
    }
}

// Отображение данных магазина
function renderShopData() {
    // Все покемоны игрока - это "приобретённые"
    const ownedPokemons = AppState.pokemons;
    // Все покемоны из магазина для покупки
    const buyPokemons = AppState.shopPokemons;
    
    // Все скиллы игрока - это "приобретённые"
    const ownedSkills = AppState.skills;
    // Все скиллы из магазина для покупки
    const buySkills = AppState.shopSkills;
    
    // Рендер покемонов
    renderCards(elements.shopPokemonOwned, ownedPokemons, 'pokemon', 'owned');
    renderCards(elements.shopPokemonBuy, buyPokemons, 'pokemon', 'buy');
    
    // Рендер скиллов (группируем одинаковые)
    renderGroupedSkills(elements.shopSkillOwned, ownedSkills, 'owned');
    renderCards(elements.shopSkillBuy, buySkills, 'skill', 'buy');
}

// Ренер карточек
function renderCards(container, items, type, mode) {
    if (!container) {
        console.error(`Container not found for ${type} ${mode}`);
        return;
    }
    
    container.innerHTML = '';
    
    if (!items || items.length === 0) {
        container.innerHTML = '<div class="empty-state">Пусто</div>';
        return;
    }
    
    items.forEach(item => {
        const card = createCard(item, type, mode);
        container.appendChild(card);
    });
}

// Группировка и рендер скиллов
function renderGroupedSkills(container, skills, mode) {
    if (!container) {
        console.error('Container not found for skills');
        return;
    }
    
    container.innerHTML = '';
    
    if (!skills || skills.length === 0) {
        container.innerHTML = '<div class="empty-state">Пусто</div>';
        return;
    }
    
    // Группируем скиллы по имени
    const skillGroups = {};
    skills.forEach(skill => {
        const skillName = skill.skill ? skill.skill.name : skill.name;
        if (!skillGroups[skillName]) {
            skillGroups[skillName] = [];
        }
        skillGroups[skillName].push(skill);
    });
    
    // Создаём карточки для каждой группы
    Object.keys(skillGroups).forEach(skillName => {
        const group = skillGroups[skillName];
        const card = createGroupedSkillCard(group, mode);
        container.appendChild(card);
    });
}

// Создание карточки группы скиллов
function createGroupedSkillCard(skillGroup, mode) {
    const card = document.createElement('div');
    card.className = `card card-${mode}`;
    
    // Берём первый скилл из группы для отображения информации
    const firstSkill = skillGroup[0];
    const skill = firstSkill.skill || firstSkill;
    const name = skill.name || 'Unknown';
    const quantity = skillGroup.length;
    
    // Изображение
    const imageUrl = getSkillImage(firstSkill);
    const placeholderImage = 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"%3E%3Crect x="10" y="10" width="80" height="80" fill="%233b4cca" rx="10"/%3E%3Ctext x="50" y="60" text-anchor="middle" fill="white" font-size="40"%3E⚡%3C/text%3E%3C/svg%3E';
    
    let content = `
        <img src="${imageUrl || placeholderImage}" alt="${name}" class="card-image" onerror="this.src='${placeholderImage}'">
        <div class="card-name">${name}</div>
        <div class="card-type">Скилл x${quantity}</div>
        <div class="card-power">💚 Лечение: ${skill.heal || 0}</div>
        <div class="card-power">💥 Урон: ${skill.harm || 0}</div>
    `;
    
    // Добавляем кнопку "Вернуть" для приобретённых скиллов
    if (mode === 'owned' && quantity > 0) {
        // Берём первый доступный скилл для возврата (не возвращённый)
        const availableSkill = skillGroup.find(s => s.status !== 'RETURNED');
        if (availableSkill) {
            content += `
                <button class="btn-buy btn-return" onclick="openReturnModal('${availableSkill.id}', '${name}', ${skill.price || 0})">Вернуть</button>
            `;
        }
    }
    
    card.innerHTML = content;
    return card;
}

// Получение URL изображения для покемона
function getPokemonImage(item) {
    // Берём imageName из ответа API
    const imageName = item.imageName || item.name;
    return getPokemonImageFromName(imageName);
}

// Получение URL изображения для покемона по имени
function getPokemonImageFromName(imageName) {
    if (!imageName) return null;
    // Преобразуем имя в формат для PokeAPI: нижний регистр, пробелы заменяем на дефисы
    const cleanName = String(imageName).toLowerCase().replace(/\s+/g, '-');
    const url = `https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/${cleanName}.png`;
    console.log('getPokemonImageFromName:', imageName, '->', url);
    return url;
}

// Получение URL изображения для скилла
function getSkillImage(item) {
    // Берём imageName из ответа API
    const skill = item.skill || item;
    const imageName = skill.imageName || skill.name;
    if (!imageName) return null;
    // Преобразуем имя в формат для PokeAPI: нижний регистр, пробелы заменяем на дефисы
    const cleanName = String(imageName).toLowerCase().replace(/\s+/g, '-');
    return `https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/items/dream-world/${cleanName}.png`;
}

// Получение URL изображения для скилла по имени
function getSkillImageByName(skillName) {
    if (!skillName) return null;
    const cleanName = String(skillName).toLowerCase().replace(/\s+/g, '-');
    return `https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/items/dream-world/${cleanName}.png`;
}

// Создание карточки
function createCard(item, type, mode) {
    const card = document.createElement('div');
    card.className = `card card-${mode}`;
    
    // Для скиллов получаем данные из вложенного объекта skill
    const skill = item.skill || item;
    const name = item.name || (skill && skill.name) || 'Unknown';
    
    // Получаем изображение в зависимости от типа
    let imageUrl = null;
    if (type === 'pokemon') {
        imageUrl = getPokemonImage(item);
    } else {
        imageUrl = getSkillImage(item);
    }
    
    // Если изображение не загрузилось, используем заглушку
    const placeholderImage = type === 'pokemon'
        ? 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"%3E%3Ccircle cx="50" cy="50" r="45" fill="%23ff3e3e" stroke="%232c3e50" stroke-width="3"/%3E%3Ccircle cx="50" cy="50" r="15" fill="%232c3e50"/%3E%3Cline x1="5" y1="50" x2="95" y2="50" stroke="%232c3e50" stroke-width="3"/%3E%3C/svg%3E'
        : 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"%3E%3Crect x="10" y="10" width="80" height="80" fill="%233b4cca" rx="10"/%3E%3Ctext x="50" y="60" text-anchor="middle" fill="white" font-size="40"%3E⚡%3C/text%3E%3C/svg%3E';
    
    let content = `
        <img src="${imageUrl || placeholderImage}" alt="${name}" class="card-image" onerror="this.src='${placeholderImage}'">
    `;
    
    if (type === 'pokemon') {
        const typeName = item.pokemonType ? getPokemonTypeName(item.pokemonType) : 'Покемон';
        
        // Название показываем только для "приобретённых" покемонов
        if (mode === 'owned') {
            content += `<div class="card-name">${name}</div>`;
        }
        
        content += `<div class="card-type">${typeName}</div>`;
        
        // Уровень и победы показываем только для "приобретённых" покемонов
        if (mode === 'owned') {
            content += `
                <div class="card-power">🎯 Уровень: ${item.pokemonLevel || item.pokemonlevel || '-'}</div>
                <div class="card-power">🏆 Побед: ${item.winAmt || item.win_amt || 0}</div>
            `;
            
            // Добавляем обработчик клика для открытия модального окна
            card.style.cursor = 'pointer';
            card.addEventListener('click', () => openPokemonModal(item));
        }
    } else {
        content += `
            <div class="card-name">${name}</div>
            <div class="card-type">Скилл</div>
            <div class="card-power">💚 Лечение: ${skill.heal || 0}</div>
            <div class="card-power">💥 Урон: ${skill.harm || 0}</div>
        `;
    }
    
    // Цена может быть в item или в skill
    const price = item.price || (skill && skill.price) || 0;
    if (mode === 'buy') {
        content += `
            <div class="card-price">💰 ${price}</div>
            <button class="btn-buy" onclick="buyItem('${type}', '${item.id}')">Купить</button>
        `;
    }
    
    card.innerHTML = content;
    return card;
}

// Получение названия типа покемона
function getPokemonTypeName(type) {
    const typeNames = {
        'FIRE': '🔥 Огонь',
        'WATER': '💧 Вода',
        'GRASS': '🌿 Трава',
        'ELECTRIC': '⚡ Электричество',
        'ELECTRICITY': '⚡ Электричество',
        'ICE': '❄️ Лёд',
        'FIGHTING': '🥊 Боевой',
        'POISON': '☠️ Яд',
        'GROUND': '🏔️ Земля',
        'FLYING': '🪁 Летающий',
        'PSYCHIC': '🔮 Психический',
        'BUG': '🐛 Насекомый',
        'ROCK': '🪨 Камень',
        'GHOST': '👻 Призрак',
        'DRAGON': '🐉 Дракон',
        'NORMAL': '⭐ Обычный',
        'DARK': '🌙 Тьма',
        'STEEL': '⚙️ Сталь',
        'FAIRY': '🧚 Фея'
    };
    return typeNames[type] || type || 'Покемон';
}

// Покупка предмета
window.buyItem = async function(type, id) {
    if (!AppState.player || !AppState.player.id) {
        return;
    }

    const body = {
        playerId: AppState.player.id,
        [type === 'pokemon' ? 'pokemonId' : 'skillId']: id
    };

    try {
        const endpoint = type === 'pokemon'
            ? `${API_BASE_URL}/shop/buy/pokemon`
            : `${API_BASE_URL}/shop/buy/skill`;

        const response = await fetch(endpoint, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(body)
        });

        if (response.ok) {
            await loadShopData();
            await updatePlayerData();
        }
    } catch (error) {
        console.error('Buy error:', error);
    }
};

// Обновление данных игрока
async function updatePlayerData() {
    if (!AppState.player || !AppState.player.id) return;
    
    try {
        const response = await fetch(`${API_BASE_URL}/player/${AppState.player.id}`);
        if (response.ok) {
            const player = await response.json();
            AppState.player = player;
            savePlayerToStorage(player);
            renderPlayerData();
        }
    } catch (error) {
        console.error('Error updating player data:', error);
    }
}

// Текущий редактируемый покемон
let currentEditingPokemon = null;

// Текущий скилл для возврата
let currentReturnSkillId = null;

// Открытие модального окна
function openPokemonModal(pokemon) {
    currentEditingPokemon = pokemon;
    
    // Заполняем данные
    elements.modalPokemonName.value = pokemon.name || '';
    elements.modalPokemonType.textContent = getPokemonTypeName(pokemon.pokemonType);
    elements.modalPokemonLevel.textContent = pokemon.pokemonLevel || '-';
    elements.modalPokemonWins.textContent = pokemon.winAmt || 0;
    
    // Изображение
    const imageUrl = getPokemonImage(pokemon);
    const placeholderImage = 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"%3E%3Ccircle cx="50" cy="50" r="45" fill="%23ff3e3e" stroke="%232c3e50" stroke-width="3"/%3E%3Ccircle cx="50" cy="50" r="15" fill="%232c3e50"/%3E%3Cline x1="5" y1="50" x2="95" y2="50" stroke="%232c3e50" stroke-width="3"/%3E%3C/svg%3E';
    elements.modalPokemonImg.src = imageUrl || placeholderImage;
    elements.modalPokemonImg.onerror = () => { elements.modalPokemonImg.src = placeholderImage; };
    
    // Показываем модальное окно
    elements.pokemonModal.classList.remove('hidden');
}

// Закрытие модального окна
function closeModal() {
    elements.pokemonModal.classList.add('hidden');
    currentEditingPokemon = null;
}

// Открытие модального окна возврата скилла
window.openReturnModal = function(skillId, skillName, price) {
    currentReturnSkillId = skillId;
    
    elements.returnSkillInfo.innerHTML = `
        <div class="return-skill-name"><strong>${skillName}</strong></div>
        <div class="return-skill-price">💰 Возврат: ${price}</div>
    `;
    
    elements.returnModal.classList.remove('hidden');
};

// Закрытие модального окна возврата
function closeReturnModal() {
    elements.returnModal.classList.add('hidden');
    currentReturnSkillId = null;
}

// Подтверждение возврата скилла
async function confirmReturnSkill() {
    if (!currentReturnSkillId) return;

    try {
        const response = await fetch(`${API_BASE_URL}/shop/return/skill/${currentReturnSkillId}`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            }
        });

        if (response.ok) {
            closeReturnModal();
            await loadShopData();
            await updatePlayerData();
        }
    } catch (error) {
        console.error('Return skill error:', error);
    }
}

// Сохранение имени покемона
async function savePokemonName() {
    if (!currentEditingPokemon) return;

    const newName = elements.modalPokemonName.value.trim();
    if (!newName) {
        return;
    }

    try {
        const response = await fetch(`${API_BASE_URL}/player/pokemon`, {
            method: 'PATCH',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                id: currentEditingPokemon.id,
                name: newName
            })
        });

        if (response.ok) {
            closeModal();
            await loadShopData();
        }
    } catch (error) {
        console.error('Save pokemon name error:', error);
    }
}

// ==================== ИГРОВАЯ ЛОГИКА ====================

// Открытие модального окна выбора размерности игры
window.openGameSizeModal = function() {
    if (!AppState.pokemons || AppState.pokemons.length === 0) {
        return;
    }

    renderGameSizeList();
    elements.gameSizeModal.classList.remove('hidden');
};

// Закрытие модального окна выбора размерности
function closeGameSizeModal() {
    elements.gameSizeModal.classList.add('hidden');
}

// Отображение списка размерности игр
function renderGameSizeList() {
    elements.gameSizeList.innerHTML = '';
    
    const sizes = [
        { size: 1, label: '1 × 1', description: 'Один покемон против одного' },
        { size: 2, label: '2 × 2', description: 'Два покемона против двух' },
        { size: 3, label: '3 × 3', description: 'Три покемона против трёх' },
        { size: 4, label: '4 × 4', description: 'Четыре покемона против четырёх' }
    ];
    
    sizes.forEach(option => {
        const card = document.createElement('div');
        card.className = 'game-size-card';
        card.innerHTML = `
            <div class="game-size-label">${option.label}</div>
            <div class="game-size-description">${option.description}</div>
        `;
        card.style.cssText = `
            padding: 20px;
            margin: 10px 0;
            border: 2px solid #3b4cca;
            border-radius: 8px;
            cursor: pointer;
            transition: all 0.2s;
            text-align: center;
        `;
        card.addEventListener('mouseover', () => {
            card.style.background = '#3b4cca';
            card.style.color = 'white';
        });
        card.addEventListener('mouseout', () => {
            card.style.background = '';
            card.style.color = '';
        });
        card.addEventListener('click', () => {
            // СРАЗУ отправляем запрос на старт игры с выбранной размерностью
            startGameBySize(option.size);
        });
        
        elements.gameSizeList.appendChild(card);
    });
}

// Старт игры по выбранной размерности - СРАЗУ отправляем /game/start
async function startGameBySize(gameSize) {
    closeGameSizeModal();

    try {
        const response = await fetch(`${API_BASE_URL}/game/start`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                gameType: 'COMPUTER',
                size: gameSize
            })
        });

        if (response.ok) {
            const locationHeader = response.headers.get('Location');
            console.log('Location header:', locationHeader);

            if (!locationHeader) {
                console.error('Location header is missing!');
                return;
            }

            const gameIdMatch = locationHeader.match(/\/game\/join\/([^\/\?]+)$/);
            const gameId = gameIdMatch ? gameIdMatch[1] : null;

            if (!gameId) {
                console.error('Failed to extract gameId from Location:', locationHeader);
                const altMatch = locationHeader.match(/([0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12})/i);
                if (altMatch) {
                    AppState.gameId = altMatch[1];
                    console.log('GameId extracted with alt regex:', AppState.gameId);
                } else {
                    return;
                }
            } else {
                console.log('Game created, gameId:', gameId);
                AppState.gameId = gameId;
            }

            openPokemonSelectModal(gameSize, locationHeader);
        }
    } catch (error) {
        console.error('Start game error:', error);
    }
}

// Открытие модального окна выбора покемонов для игры
window.openPokemonSelectModal = function(requiredSize, locationHeader) {
    console.log('openPokemonSelectModal: pokemons=', AppState.pokemons, 'count=', AppState.pokemons?.length);

    if (!AppState.pokemons || AppState.pokemons.length === 0) {
        return;
    }

    // Устанавливаем контекст выбора для битвы
    AppState.pokemonSelectContext = 'битвы';
    AppState.gameSize = requiredSize;
    AppState.selectedPokemonIds = [];
    AppState.wsLocationHeader = locationHeader;  // Сохраняем Location для WebSocket

    renderPokemonSelectList(requiredSize);
    updatePokemonSelectInfo(requiredSize, AppState.pokemonSelectContext);
    elements.pokemonSelectModal.classList.remove('hidden');
};

// Закрытие модального окна выбора покемона
function closePokemonSelectModal() {
    // Очищаем ошибку
    elements.pokemonSelectError.style.display = 'none';
    elements.pokemonSelectError.textContent = '';
    elements.pokemonSelectModal.classList.add('hidden');
}

// Обновление информации о выборе покемонов
function updatePokemonSelectInfo(requiredSize) {
    const selectedCount = AppState.selectedPokemonIds.length;
    elements.pokemonSelectInfo.innerHTML = `
        <p style="margin-bottom: 15px; font-size: 14px; color: #666;">
            Выберите ${requiredSize} покемонов для битвы. Выбрано: <strong>${selectedCount} из ${requiredSize}</strong>
        </p>
    `;
    
    // Активируем кнопку только если выбрано нужное количество
    elements.pokemonSelectConfirmBtn.disabled = selectedCount !== requiredSize;
}

// Отображение списка покемонов для выбора (множественный выбор)
function renderPokemonSelectList(requiredSize) {
    elements.pokemonSelectList.innerHTML = '';
    
    // Устанавливаем стили контейнера для flex-раскладки
    elements.pokemonSelectList.style.display = 'flex';
    elements.pokemonSelectList.style.flexWrap = 'wrap';
    elements.pokemonSelectList.style.justifyContent = 'center';
    elements.pokemonSelectList.style.gap = '15px';

    console.log('renderPokemonSelectList: pokemons=', AppState.pokemons);

    AppState.pokemons.forEach(pokemon => {
        const card = document.createElement('div');
        card.className = 'pokemon-select-card';

        const isSelected = AppState.selectedPokemonIds.includes(pokemon.id);
        console.log('renderPokemonSelectList: pokemon=', pokemon.name, 'isSelected=', isSelected);

        const imageUrl = getPokemonImage(pokemon);
        console.log('renderPokemonSelectList: pokemon=', pokemon.name, 'imageUrl=', imageUrl);
        const placeholderImage = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAxMDAgMTAwIj48Y2lyY2xlIGN4PSI1MCIgY3k9IjUwIiByPSI0NSIgZmlsbD0iI2ZmM2UzZSIgc3Ryb2tlPSIjMmMzZTUwIiBzdHJva2Utd2lkdGg9IjMiLz48Y2lyY2xlIGN4PSI1MCIgY3k9IjUwIiByPSIxNSIgZmlsbD0iIzJjM2U1MCIvPjxsaW5lIHgxPSI1IiB5MT0iNTAiIHgyPSI5NSIgeTI9IjUwIiBzdHJva2U9IiMyYzNlNTAiIHN0cm9rZS13aWR0aD0iMyIvPjwvc3ZnPg==';

        const pokemonName = pokemon.name || 'Unknown';
        const pokemonLevel = pokemon.pokemonLevel || pokemon.pokemonlevel || 1;
        const borderColor = isSelected ? '#3b4cca' : '#ddd';
        const bgColor = isSelected ? '#e8f0fe' : 'white';
        const checkmark = isSelected ? '✓' : '';

        card.style.cssText = `
            position: relative;
            padding: 15px;
            margin: 0;
            border: 2px solid ${borderColor};
            border-radius: 8px;
            cursor: pointer;
            transition: all 0.2s;
            width: 180px;
            min-height: 220px;
            text-align: center;
            background: ${bgColor};
            box-sizing: border-box;
        `;

        card.innerHTML = `
            <div style="position: absolute; top: 10px; right: 10px; width: 24px; height: 24px; border-radius: 50%; background: ${isSelected ? '#3b4cca' : '#ddd'}; border: 2px solid #3b4cca; display: flex; align-items: center; justify-content: center; font-size: 14px; font-weight: bold; z-index: 1;">${checkmark}</div>
            <div style="height: 100px; display: flex; align-items: center; justify-content: center; margin-bottom: 10px;">
                <img src="${imageUrl || placeholderImage}" alt="${pokemonName}" onerror="this.onerror=null; this.src='${placeholderImage}';" style="max-width: 100px; max-height: 100px; object-fit: contain;">
            </div>
            <div class="pokemon-select-name" style="font-weight: bold; margin-bottom: 5px; font-size: 14px; word-wrap: break-word; white-space: normal; min-height: 40px;">${pokemonName}</div>
            <div class="pokemon-select-level" style="font-size: 12px; color: #666;">Ур. ${pokemonLevel}</div>
        `;

        card.addEventListener('click', (e) => {
            console.log('=== POKEMON CARD CLICKED ===');
            console.log('  event target:', e.target);
            console.log('  pokemonId:', pokemon.id);
            console.log('  pokemon name:', pokemon.name);
            console.log('  requiredSize:', requiredSize);
            togglePokemonSelection(pokemon.id, requiredSize);
        });

        elements.pokemonSelectList.appendChild(card);
    });
}

// Переключение выбора покемона
function togglePokemonSelection(pokemonId, requiredSize) {
    console.log('togglePokemonSelection: called with pokemonId=', pokemonId, 'requiredSize=', requiredSize);
    console.log('  before: selectedPokemonIds=', AppState.selectedPokemonIds, 'length=', AppState.selectedPokemonIds.length);
    
    const index = AppState.selectedPokemonIds.indexOf(pokemonId);

    if (index > -1) {
        // Уже выбран - снимаем выбор
        AppState.selectedPokemonIds.splice(index, 1);
        console.log('togglePokemonSelection: deselected', pokemonId, 'selectedPokemonIds:', AppState.selectedPokemonIds);
    } else {
        // Не выбран - добавляем если можно
        if (AppState.selectedPokemonIds.length < requiredSize) {
            AppState.selectedPokemonIds.push(pokemonId);
            console.log('togglePokemonSelection: selected', pokemonId, 'selectedPokemonIds:', AppState.selectedPokemonIds);
        } else {
            // Уже выбрано максимум
            console.log('togglePokemonSelection: max reached', requiredSize);
            showPokemonSelectError(`Максимум выбрано ${requiredSize} покемонов`);
            return;
        }
    }

    console.log('  after: selectedPokemonIds=', AppState.selectedPokemonIds, 'length=', AppState.selectedPokemonIds.length);

    // Очищаем ошибку при изменении выбора
    elements.pokemonSelectError.style.display = 'none';
    elements.pokemonSelectError.textContent = '';

    // Перерисовываем список и обновляем информацию
    renderPokemonSelectList(requiredSize);
    updatePokemonSelectInfo(requiredSize, AppState.pokemonSelectContext);
}

// Подтверждение выбора покемонов и подключение к WebSocket
async function confirmPokemonSelectionAndStartGame() {
    console.log('=== confirmPokemonSelectionAndStartGame START ===');
    console.log('  pokemonSelectContext:', AppState.pokemonSelectContext);
    console.log('  selectedPokemonIds:', AppState.selectedPokemonIds);
    console.log('  storyLevelData:', AppState.storyLevelData);
    console.log('  storyLevelCharacters:', AppState.storyLevelData?.storyLevelCharacters);

    const context = AppState.pokemonSelectContext || 'битвы';
    console.log('  context resolved:', context);

    if (context === 'истории') {
        // Для истории - проверяем storyLevelData
        const requiredCount = AppState.storyLevelData?.storyLevelCharacters?.length || 1;
        console.log('  requiredCount from storyLevelCharacters.length:', requiredCount);
        console.log('  selectedPokemonIds.length:', AppState.selectedPokemonIds.length);

        if (AppState.selectedPokemonIds.length === 0) {
            showPokemonSelectError(`Выберите ${requiredCount} покемонов для истории`);
            return;
        }

        if (AppState.selectedPokemonIds.length !== requiredCount) {
            showPokemonSelectError(`Выберите ровно ${requiredCount} покемонов (выбрано ${AppState.selectedPokemonIds.length})`);
            return;
        }

        console.log('  ✓ Все проверки пройдены, запускаем уровень');
        // Очищаем ошибку и закрываем окно
        elements.pokemonSelectError.style.display = 'none';
        closePokemonSelectModal();
        console.log('  Calling startStoryLevelWithSelectedPokemon...');
        startStoryLevelWithSelectedPokemon();
    } else {
        // Для обычной битвы
        if (AppState.selectedPokemonIds.length === 0 || !AppState.gameId) {
            showPokemonSelectError('Выберите покемонов для битвы');
            return;
        }

        // Очищаем ошибку и закрываем окно
        elements.pokemonSelectError.style.display = 'none';
        closePokemonSelectModal();

        // Подключаемся к WebSocket и отправляем сообщение с выбранными покемонами
        connectToGameAndJoin(AppState.gameId, AppState.wsLocationHeader, AppState.selectedPokemonIds);
    }
}

// Присоединение к существующей игре (для текущих игр из списка)
async function joinGame(gameId) {
    try {
        console.log('Joining existing game:', gameId);
        AppState.gameId = gameId;

        // Сначала подключаемся к WebSocket, чтобы получить данные игры
        connectToGameAndJoin(gameId, null, []);
    } catch (error) {
        console.error('Join game error:', error);
    }
}

// Открытие модального окна выбора истории
window.openStorySelectModal = async function() {
    try {
        const response = await fetch(`${API_BASE_URL}/story`);
        if (response.ok) {
            const stories = await response.json();
            renderStorySelectList(stories);
            elements.storySelectModal.classList.remove('hidden');
        }
    } catch (error) {
        console.error('Error loading stories:', error);
    }
};

// Закрытие модального окна выбора истории
function closeStorySelectModal() {
    elements.storySelectModal.classList.add('hidden');
    elements.storySelectList.innerHTML = '';
}

// Отображение списка историй для выбора
function renderStorySelectList(stories) {
    elements.storySelectList.innerHTML = '';

    if (!stories || stories.length === 0) {
        elements.storySelectList.innerHTML = '<div class="empty-state">Нет доступных историй</div>';
        return;
    }

    // Устанавливаем стили контейнера для flex-раскладки
    elements.storySelectList.style.display = 'flex';
    elements.storySelectList.style.flexWrap = 'wrap';
    elements.storySelectList.style.justifyContent = 'center';
    elements.storySelectList.style.gap = '20px';

    stories.forEach(story => {
        const card = document.createElement('div');
        card.className = 'story-select-card';
        card.style.cursor = 'pointer';

        const viewStoryName = story.viewStoryName || 'История';
        const storyDescription = story.storyDescription || 'Описание отсутствует';
        // storyLevelProgress - это объект, проверяем наличие storyLevelProgressId
        const hasProgress = story.storyLevelProgress && story.storyLevelProgress.storyLevelProgressId;

        // Определяем текст кнопки
        const buttonText = hasProgress ? '🔄 Продолжить' : '▶️ Начать историю';

        card.innerHTML = `
            <div class="story-select-header">
                <h3 class="story-select-name">${viewStoryName}</h3>
            </div>
            <p class="story-select-description">${storyDescription}</p>
            <div class="story-select-footer">
                <button class="btn-start-story-card">${buttonText}</button>
            </div>
        `;

        card.style.cssText = `
            padding: 20px;
            border: 2px solid #7d3c98;
            border-radius: 12px;
            background: linear-gradient(135deg, #9b59b6 0%, #8e44ad 100%);
            color: white;
            transition: all 0.3s ease;
            width: 280px;
            text-align: left;
        `;

        card.addEventListener('mouseover', () => {
            card.style.background = 'linear-gradient(135deg, #a569bd 0%, #9b59b6 100%)';
            card.style.transform = 'translateY(-5px)';
            card.style.boxShadow = '0 10px 30px rgba(155, 89, 182, 0.5)';
            card.style.borderColor = '#a569bd';
        });

        card.addEventListener('mouseout', () => {
            card.style.background = 'linear-gradient(135deg, #9b59b6 0%, #8e44ad 100%)';
            card.style.transform = 'translateY(0)';
            card.style.boxShadow = 'none';
            card.style.borderColor = '#7d3c98';
        });

        card.addEventListener('click', () => {
            selectStory(story);
        });

        elements.storySelectList.appendChild(card);
    });
}

// Обработка клика по карточке истории в списке "Текущие прохождения"
// Метод /story/start НЕ вызывается - всегда начинаем с /nextLevel
async function handleStoryCardClick(story) {
    console.log('=== handleStoryCardClick START ===');
    console.log('  story:', story);

    if (!AppState.player || !AppState.player.id) {
        return;
    }

    // storyProgressId = id из ответа GET /api/v1/player/{playerId}/story
    const storyProgressId = story.id;
    console.log('  storyProgressId:', storyProgressId);

    // Сохраняем storyProgressId в AppState (нужно для joinExistingStoryLevel)
    AppState.storyProgressId = storyProgressId;

    // Очищаем состояние предыдущей игры/истории
    console.log('  Clearing previous game/story state...');
    disconnectFromGame();
    AppState.gameId = null;
    AppState.gameData = null;
    AppState.playerGamePokemons = [];
    AppState.enemyGamePokemons = [];
    AppState.storyLevelProgressId = null;
    AppState.storyLevelData = null;
    AppState.storyCharacters = [];
    AppState.currentCharacterIndex = 0;
    AppState.selectedPokemonIds = [];

    // 1. Вызываем GET /api/v1/story/{storyProgressId}/nextLevel
    console.log('  [API] Calling /story/{id}/nextLevel...');
    await processStoryNextLevel(storyProgressId);
}

// Обработка ответа /nextLevel - проверка storyLevelProgressId
async function processStoryNextLevel(storyProgressId) {
    console.log('=== processStoryNextLevel START ===');
    console.log('  storyProgressId:', storyProgressId);

    try {
        // 1. Вызываем GET /api/v1/story/{storyProgressId}/nextLevel
        const response = await fetch(`${API_BASE_URL}/story/${storyProgressId}/nextLevel`);
        console.log('  /nextLevel response status:', response.status);

        if (!response.ok) {
            console.error('  /nextLevel failed:', response.status);
            return;
        }

        const levelData = await response.json();
        console.log('  /nextLevel response:', levelData);

        // Проверяем storyLevelProgressId в ответе
        const storyLevelProgressId = levelData.storyLevelProgressId;
        console.log('  storyLevelProgressId:', storyLevelProgressId);

        if (storyLevelProgressId) {
            // 2. storyLevelProgressId не пустой - подключаемся к WS и играем
            console.log('  storyLevelProgressId exists - joining existing game...');
            // Сохраняем данные уровня ПЕРЕД подключением (для фона)
            AppState.storyLevelData = levelData;
            // Сохраняем storyCharacters для фраз завершения
            AppState.storyCharacters = levelData.storyLevelCharacters || [];
            console.log('  storyCharacters loaded:', AppState.storyCharacters.length);
            await joinExistingStoryLevel(storyLevelProgressId);
        } else {
            // 3. storyLevelProgressId пустой - показываем карточку уровня
            console.log('  storyLevelProgressId is empty - showing level card...');
            AppState.storyProgressId = storyProgressId;
            showStoryLevelCard(levelData);
        }
    } catch (error) {
        console.error('Error in processStoryNextLevel:', error);
    }
}

// Подключение к существующему story-уровню через WebSocket
// Предполагается, что AppState.storyLevelData уже загружен из /nextLevel
async function joinExistingStoryLevel(storyLevelProgressId) {
    console.log('=== joinExistingStoryLevel ===');
    console.log('  storyLevelProgressId:', storyLevelProgressId);
    console.log('  storyLevelData:', AppState.storyLevelData);

    // Сохраняем storyLevelProgressId в AppState
    AppState.storyLevelProgressId = storyLevelProgressId;

    try {
        // Создаем SockJS соединение
        disconnectFromGame();
        const socket = new SockJS('/ws');
        AppState.stompClient = Stomp.over(socket);
        AppState.stompClient.debug = (str) => console.log('STOMP:', str);

        AppState.stompClient.connect({}, () => {
            console.log('✓ STOMP connected for existing story level');

            // 1. СНАЧАЛА подписываемся на /story/level/update/{storyLevelProgressId}
            const updatePath = `/story/level/update/${storyLevelProgressId}`;
            console.log('  [SUBSCRIBE] Story update path:', updatePath);

            AppState.stompClient.subscribe(updatePath, (message) => {
                console.log('=== STORY UPDATE MESSAGE RECEIVED ===');
                try {
                    const gameData = JSON.parse(message.body);
                    handleStoryGameMessage(gameData);
                } catch (error) {
                    console.error('✗ Error parsing story game data:', error);
                }
            });

            // 2. Подписываемся на /story/level/move/{storyLevelProgressId}
            const movePath = `/story/level/move/${storyLevelProgressId}`;
            console.log('  [SUBSCRIBE] Story move path:', movePath);

            AppState.stompClient.subscribe(movePath, (message) => {
                console.log('=== STORY MOVE MESSAGE RECEIVED ===');
                try {
                    const gameData = JSON.parse(message.body);
                    handleStoryGameMessage(gameData);
                } catch (error) {
                    console.error('✗ Error parsing story move data:', error);
                }
            });

            console.log('✓ Subscriptions created');

            // 3. ТОЛЬКО ПОСЛЕ подписки отправляем join сообщение
            const sendPath = `/play/story/level/join/${storyLevelProgressId}`;
            console.log('  [SEND] Join message to:', sendPath);

            const joinMessage = {
                playerId: AppState.player.id,
                playerPokemonIdList: [] // Для продолжения игры покемоны уже есть на сервере
            };
            AppState.stompClient.send(sendPath, {}, JSON.stringify(joinMessage));
            console.log('✓ Join message sent AFTER subscriptions');

            console.log('=== joinExistingStoryLevel COMPLETE ===');
            showStoryGamePage();
        }, (error) => {
            console.error('✗ STOMP connection error:', error);
        });
    } catch (error) {
        console.error('Error joining story level:', error);
    }
}

// Выбор истории из модального окна (НОВАЯ история) - вызывает /story/start
async function selectStory(story) {
    console.log('=== selectStory (NEW story from modal) START ===');
    console.log('  story:', story);

    if (!AppState.player || !AppState.player.id) {
        return;
    }

    // Очищаем состояние предыдущей игры/истории
    console.log('  Clearing previous game/story state...');
    disconnectFromGame();
    AppState.gameId = null;
    AppState.gameData = null;
    AppState.playerGamePokemons = [];
    AppState.enemyGamePokemons = [];
    AppState.storyLevelProgressId = null;
    AppState.storyLevelData = null;
    AppState.storyCharacters = [];
    AppState.currentCharacterIndex = 0;
    AppState.selectedPokemonIds = [];

    // Закрываем модальное окно выбора
    closeStorySelectModal();

    // Вызываем /story/start для начала новой истории
    console.log('  [API] Calling /story/start...');
    const startStoryDTO = {
        playerId: AppState.player.id,
        storyId: story.id
    };

    try {
        const response = await fetch(`${API_BASE_URL}/story/start`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(startStoryDTO)
        });

        if (!response.ok) {
            console.error('Failed to start story:', response.status);
            return;
        }

        const storyProgress = await response.json();
        console.log('  StoryProgress created:', storyProgress);

        AppState.storyProgressId = storyProgress.id;
        console.log('  storyProgressId:', AppState.storyProgressId);

        // После старта - вызываем /nextLevel
        await processStoryNextLevel(AppState.storyProgressId);
    } catch (error) {
        console.error('Error starting story:', error);
    }
}

// Загрузка следующего уровня истории
async function loadStoryNextLevel(storyProgressId) {
    console.log('=== loadStoryNextLevel START ===');
    console.log('  storyProgressId:', storyProgressId);

    try {
        // Сохраняем storyProgressId ПЕРЕД очисткой
        const savedStoryProgressId = storyProgressId;
        console.log('  [SAVE] savedStoryProgressId:', savedStoryProgressId);

        // 0. ПОЛНАЯ очистка состояния предыдущего уровня
        console.log('  [CLEANUP] Disconnecting WebSocket...');
        disconnectFromGame();

        console.log('  [CLEANUP] Clearing story state...');
        AppState.storyProgressId = storyProgressId;
        AppState.storyLevelProgressId = null;
        AppState.storyLevelData = null;
        AppState.storyCharacters = [];
        AppState.currentCharacterIndex = 0;
        AppState.selectedPokemonIds = [];
        AppState.playerGamePokemons = [];
        AppState.enemyGamePokemons = [];
        AppState.pokemonMaxHp = {};
        AppState.lastAttackTime = {};
        AppState.lastAttackCooldown = {};
        AppState.pendingSkillCooldown = null;
        AppState.isPlayerTurn = true;
        AppState.activeAnimations = 0;

        console.log('  [CLEANUP] Removing story scene...');
        const existingScene = document.getElementById('story-scene');
        if (existingScene) existingScene.remove();

        console.log('  [CLEANUP] Closing modals...');
        elements.storyGamePage.classList.add('hidden');
        elements.dashboardContent.classList.remove('hidden');

        // Закрываем модальное окно результата предыдущего уровня
        closeResultModal();

        // Восстанавливаем storyProgressId ПОСЛЕ closeResultModal (он мог его очистить)
        AppState.storyProgressId = savedStoryProgressId;
        console.log('  [RESTORE] storyProgressId restored:', AppState.storyProgressId);

        // 1. Вызываем GET /api/v1/story/{storyProgressId}/nextLevel
        console.log('  [API] Calling /story/{id}/nextLevel...');
        const response = await fetch(`${API_BASE_URL}/story/${storyProgressId}/nextLevel`);

        console.log('  /nextLevel response status:', response.status);
        console.log('  /nextLevel response ok:', response.ok);

        if (!response.ok) {
            console.error('✗ nextLevel response not ok:', response.status);
            if (response.status === 404) {
                console.log('All levels completed (404) - showing victory and closing story');
                showStoryCompletionAndClose(storyProgressId);
                return;
            }
            return;
        }

        // 2. Получаем данные уровня (обрабатываем пустой ответ)
        let levelData;
        try {
            levelData = await response.json();
        } catch (jsonError) {
            console.log('Empty response body (200 OK) - all levels completed');
            console.log('Showing story completion modal');
            showStoryCompletionAndClose(storyProgressId);
            return;
        }

        console.log('✓ Next level data received:', levelData);
        console.log('  levelData.viewStoryLevelName:', levelData?.viewStoryLevelName);
        console.log('  levelData.storyLevelCharacters:', levelData?.storyLevelCharacters);
        console.log('  levelData.storyLevelLocation:', levelData?.storyLevelLocation);

        if (!levelData || Object.keys(levelData).length === 0) {
            console.log('Empty level data - story completed!');
            showStoryCompletionAndClose(storyProgressId);
            return;
        }

        console.log('Showing story level card...');
        showStoryLevelCard(levelData);
        console.log('showStoryLevelCard called');
    } catch (error) {
        console.error('Error loading story level:', error);
    }
}

// Модальное окно завершения истории
function showStoryCompletionModal() {
    const modalHtml = `
        <div id="story-completion-modal" class="modal">
            <div class="modal-overlay"></div>
            <div class="modal-content story-completion-modal">
                <h2 class="modal-title">🎉 История завершена! 🎉</h2>
                <div class="modal-body">
                    <div class="completion-emoji">🏆</div>
                    <p class="completion-text">Поздравляем! Вы успешно прошли всю историю!</p>
                </div>
                <div class="modal-footer">
                    <button id="story-completion-ok-btn" class="btn-primary">В кабинет</button>
                </div>
            </div>
        </div>
    `;

    const tempContainer = document.createElement('div');
    tempContainer.innerHTML = modalHtml;
    const modal = tempContainer.firstElementChild;
    document.body.appendChild(modal);

    modal.querySelector('.modal-overlay').addEventListener('click', () => {
        modal.remove();
        showDashboard();
    });

    modal.querySelector('#story-completion-ok-btn').addEventListener('click', () => {
        modal.remove();
        showDashboard();
    });

    setTimeout(() => modal.classList.add('active'), 10);
}

// Показ победы и закрытие истории (когда /nextLevel вернул пустое тело)
function showStoryCompletionAndClose(storyProgressId) {
    console.log('=== showStoryCompletionAndClose ===');
    console.log('  storyProgressId:', storyProgressId);

    // Разрываем WebSocket соединение если есть
    disconnectFromGame();
    console.log('WebSocket disconnected');

    // Сбрасываем состояние истории
    AppState.storyProgressId = null;
    AppState.storyLevelProgressId = null;
    AppState.storyLevelData = null;
    AppState.storyCharacters = [];
    AppState.currentCharacterIndex = 0;
    AppState.playerGamePokemons = [];
    AppState.enemyGamePokemons = [];
    AppState.selectedPokemonIds = [];
    console.log('Story state cleared');

    // Показываем модалку победы
    const modalHtml = `
        <div id="story-victory-modal" class="modal">
            <div class="modal-overlay"></div>
            <div class="modal-content story-victory-modal">
                <h2 class="modal-title">🏆 ПОБЕДА В ИСТОРИИ! 🏆</h2>
                <div class="modal-body">
                    <div class="completion-emoji">🎊</div>
                    <p class="completion-text">Поздравляем! Вы прошли всю историю и одержали полную победу!</p>
                </div>
                <div class="modal-footer">
                    <button id="story-victory-ok-btn" class="btn-primary">В кабинет</button>
                </div>
            </div>
        </div>
    `;

    const tempContainer = document.createElement('div');
    tempContainer.innerHTML = modalHtml;
    const modal = tempContainer.firstElementChild;
    document.body.appendChild(modal);

    modal.querySelector('.modal-overlay').addEventListener('click', () => {
        modal.remove();
        showDashboard();
    });

    modal.querySelector('#story-victory-ok-btn').addEventListener('click', () => {
        modal.remove();
        showDashboard();
    });

    setTimeout(() => modal.classList.add('active'), 10);
}

// Отображение карточки уровня истории
function showStoryLevelCard(levelData) {
    console.log('=== showStoryLevelCard ===');
    console.log('  storyProgressId:', AppState.storyProgressId);
    console.log('  levelData:', levelData);
    console.log('  viewStoryLevelName:', levelData?.viewStoryLevelName);
    console.log('  storyLevelCharacters:', levelData?.storyLevelCharacters);

    // Сохраняем данные уровня в AppState
    AppState.storyLevelData = levelData;
    // Сохраняем storyCharacters для фраз завершения
    AppState.storyCharacters = levelData.storyLevelCharacters || [];
    console.log('  Saved storyLevelData to AppState');
    console.log('  storyProgressId saved:', AppState.storyProgressId);
    console.log('  storyCharacters saved:', AppState.storyCharacters.length);

    // Создаём модальное окно с информацией об уровне
    const modalHtml = `
        <div id="story-level-modal" class="modal">
            <div class="modal-overlay"></div>
            <div class="modal-content story-level-modal">
                <h2 class="modal-title">📖 ${levelData.viewStoryLevelName || 'Уровень'}</h2>
                <div class="modal-body">
                    <div class="story-level-rewards">
                        <div class="reward-item">
                            <span class="reward-icon">💰</span>
                            <span class="reward-value">${levelData.storyLevelCoin || 0} монет</span>
                        </div>
                        <div class="reward-item">
                            <span class="reward-icon">⭐</span>
                            <span class="reward-value">${levelData.storyLevelScore || 0} очков</span>
                        </div>
                    </div>
                </div>
                <div class="modal-footer">
                    <button id="start-story-level-btn" class="btn-primary">⚔️ Начать уровень</button>
                </div>
            </div>
        </div>
    `;

    // Добавляем модальное окно в DOM
    const tempContainer = document.createElement('div');
    tempContainer.innerHTML = modalHtml;
    const modal = tempContainer.firstElementChild;
    document.body.appendChild(modal);
    console.log('✓ Modal created and appended to DOM');

    // Обработчики
    modal.querySelector('.modal-overlay').addEventListener('click', () => {
        modal.remove();
        console.log('Modal removed by overlay click');
    });

    modal.querySelector('#start-story-level-btn').addEventListener('click', () => {
        console.log('Start story level button clicked');
        modal.remove();
        showStoryScene(levelData);
    });

    // Показываем модальное окно
    setTimeout(() => {
        modal.classList.add('active');
        console.log('✓ Modal active class added');
    }, 10);
}

// Отображение сцены истории с персонажами
function showStoryScene(levelData) {
    console.log('=== showStoryScene START ===');
    console.log('  storyProgressId:', AppState.storyProgressId);
    console.log('  levelData:', levelData);
    console.log('  storyLevelCharacters:', levelData?.storyLevelCharacters);
    console.log('  storyLevelLocation:', levelData?.storyLevelLocation);

    // Сохраняем данные уровня
    AppState.storyLevelData = levelData;
    AppState.storyCharacters = levelData.storyLevelCharacters || [];
    AppState.currentCharacterIndex = 0;

    console.log('  Saved to AppState: characters=', AppState.storyCharacters.length, 'index=', AppState.currentCharacterIndex);

    // Создаём полноэкранную сцену
    const sceneEl = document.createElement('div');
    sceneEl.id = 'story-scene';
    sceneEl.className = 'story-scene';

    // Фон берётся из статики Spring Boot (src/main/resources/static/game.plots/locations/)
    // Путь абсолютный — Spring Boot мапит static/ на корень /
    const locationFilename = levelData.storyLevelLocation;
    const locationPath = locationFilename ? `/game.plots/locations/${locationFilename}` : '/game.plots/locations/default.png';

    console.log('=== Story Background ===');
    console.log('  filename:', locationFilename);
    console.log('  path:', locationPath);

    sceneEl.style.backgroundSize = 'cover';
    sceneEl.style.backgroundPosition = 'center';
    sceneEl.style.backgroundImage = `url('${locationPath}')`;

    console.log('  background set to:', locationPath);
    
    sceneEl.innerHTML = `
        <div class="story-scene-overlay"></div>
        <div class="story-character-container">
            <div class="story-character-image">
                <img id="story-character-img" src="" alt="Character">
            </div>
            <div class="story-dialogue-box">
                <div class="story-character-name" id="story-character-name"></div>
                <div class="story-dialogue-text" id="story-dialogue-text"></div>
                <button id="story-next-btn" class="btn-story-next">Далее →</button>
                <button id="story-select-pokemon-btn" class="btn-story-start hidden">⚔️ Приступить к уровню</button>
            </div>
        </div>
    `;
    
    document.body.appendChild(sceneEl);
    
    // Обработчики кнопок
    sceneEl.querySelector('#story-next-btn').addEventListener('click', () => {
        console.log('Story next button clicked');
        showNextCharacter();
    });

    sceneEl.querySelector('#story-select-pokemon-btn').addEventListener('click', () => {
        console.log('Story select pokemon button clicked');
        console.log('  storyLevelData:', AppState.storyLevelData);
        console.log('  storyCharacters:', AppState.storyCharacters);
        sceneEl.remove();
        showStoryPokemonSelectModal();
    });

    // Показываем первого персонажа
    showCurrentCharacter();
}

// Показ текущего персонажа
function showCurrentCharacter() {
    const character = AppState.storyCharacters[AppState.currentCharacterIndex];
    if (!character) {
        console.error('ERROR: character is null at index', AppState.currentCharacterIndex);
        console.error('storyCharacters:', AppState.storyCharacters);
        return;
    }

    const imgEl = document.getElementById('story-character-img');
    const nameEl = document.getElementById('story-character-name');
    const textEl = document.getElementById('story-dialogue-text');
    const nextBtn = document.getElementById('story-next-btn');
    const selectPokemonBtn = document.getElementById('story-select-pokemon-btn');

    console.log('=== showCurrentCharacter ===');
    console.log('  currentCharacterIndex:', AppState.currentCharacterIndex);
    console.log('  storyCharacters.length:', AppState.storyCharacters.length);
    console.log('  character:', character);

    // Получаем данные покемона
    const playerPokemon = character.playerPokemon || {};

    // Изображение покемона - берём из playerPokemon.imageName (как в играх)
    const pokemonImageName = playerPokemon.imageName || playerPokemon.name;
    const imgSrc = pokemonImageName
        ? getPokemonImageFromName(pokemonImageName)
        : 'game.plots/characters/default.png';

    imgEl.src = imgSrc;
    imgEl.onerror = () => {
        imgEl.src = 'game.plots/characters/default.png';
    };

    // Имя покемона - берём из playerPokemon.name
    const pokemonName = playerPokemon.name || character.characterName || 'Неизвестный';
    nameEl.textContent = pokemonName;

    // Фраза
    textEl.textContent = character.startPhrase || '...';

    // Показываем кнопку "Далее" или "Приступить к уровню"
    const isLastCharacter = AppState.currentCharacterIndex === AppState.storyCharacters.length - 1;
    console.log('  isLastCharacter:', isLastCharacter);
    console.log('  nextBtn classList before:', nextBtn.classList.toString());
    console.log('  selectPokemonBtn classList before:', selectPokemonBtn.classList.toString());

    if (isLastCharacter) {
        nextBtn.classList.add('hidden');
        selectPokemonBtn.classList.remove('hidden');
        console.log('  ✓ Showing selectPokemonBtn (last character)');
    } else {
        nextBtn.classList.remove('hidden');
        selectPokemonBtn.classList.add('hidden');
        console.log('  → Showing nextBtn (not last character)');
    }

    console.log('  nextBtn classList after:', nextBtn.classList.toString());
    console.log('  selectPokemonBtn classList after:', selectPokemonBtn.classList.toString());
}

// Модальное окно выбора покемонов для истории
function showStoryPokemonSelectModal() {
    console.log('=== showStoryPokemonSelectModal START ===');
    console.log('  storyProgressId:', AppState.storyProgressId);
    console.log('  pokemons:', AppState.pokemons?.length);

    if (!AppState.pokemons || AppState.pokemons.length === 0) {
        showPokemonSelectError('У вас нет покемонов! Сначала приобретите покемона в магазине.');
        elements.pokemonSelectModal.classList.remove('hidden');
        return;
    }

    // Устанавливаем контекст выбора для истории
    AppState.pokemonSelectContext = 'истории';

    // Обновляем заголовок модального окна
    const modalTitle = document.querySelector('#pokemon-select-modal .modal-title');
    if (modalTitle) {
        modalTitle.textContent = 'Выберите покемонов для истории';
    }

    // Используем существующее модальное окно выбора покемонов
    AppState.selectedPokemonIds = [];

    // Количество покемонов для выбора = длина массива storyLevelCharacters
    const requiredSize = AppState.storyLevelData?.storyLevelCharacters?.length || 1;

    console.log('Story pokemon selection: requiredSize =', requiredSize);

    renderPokemonSelectList(requiredSize);
    updatePokemonSelectInfo(requiredSize, AppState.pokemonSelectContext);

    elements.pokemonSelectModal.classList.remove('hidden');
    console.log('✓ pokemonSelectModal shown');

    // Принудительные стили для модального окна + задержка для перерисовки
    const modal = elements.pokemonSelectModal;
    
    // Перемещаем модальное окно прямо в body, чтобы не было скрыто родительским контейнером
    if (modal.parentElement !== document.body) {
        document.body.appendChild(modal);
        console.log('✓ Modal moved to document.body');
    }
    
    // Принудительная перерисовка
    modal.offsetHeight;
    
    setTimeout(() => {
        modal.style.display = 'flex';
        modal.style.position = 'fixed';
        modal.style.top = '0';
        modal.style.left = '0';
        modal.style.width = '100%';
        modal.style.height = '100%';
        modal.style.zIndex = '9999';
        modal.style.alignItems = 'center';
        modal.style.justifyContent = 'center';
        modal.style.backgroundColor = 'rgba(0, 0, 0, 0.5)';
        console.log('✓ Modal inline styles applied after delay');
    }, 10);
}

// Обновление информации о выборе покемонов
function updatePokemonSelectInfo(requiredSize, context = 'битвы') {
    const selectedCount = AppState.selectedPokemonIds.length;
    elements.pokemonSelectInfo.innerHTML = `
        <p style="margin-bottom: 15px; font-size: 14px; color: #666;">
            Выберите ${requiredSize} покемонов для ${context}. Выбрано: <strong>${selectedCount} из ${requiredSize}</strong>
        </p>
    `;

    // Очищаем ошибку
    elements.pokemonSelectError.style.display = 'none';
    elements.pokemonSelectError.textContent = '';

    // Активируем кнопку только если выбрано нужное количество
    const isDisabled = selectedCount !== requiredSize;
    elements.pokemonSelectConfirmBtn.disabled = isDisabled;

    console.log('updatePokemonSelectInfo: selectedCount=', selectedCount, 'requiredSize=', requiredSize, 'disabled=', isDisabled);
}

// Показ ошибки в модальном окне выбора покемонов
function showPokemonSelectError(message) {
    elements.pokemonSelectError.textContent = message;
    elements.pokemonSelectError.style.display = 'block';
}

// Запуск уровня истории с выбранными покемонами
async function startStoryLevelWithSelectedPokemon() {
    console.log('=== startStoryLevelWithSelectedPokemon START ===');
    console.log('  storyProgressId:', AppState.storyProgressId);
    console.log('  storyLevelProgressId:', AppState.storyLevelProgressId);
    console.log('  selectedPokemonIds:', AppState.selectedPokemonIds);
    console.log('  pokemonSelectContext:', AppState.pokemonSelectContext);
    console.log('  storyLevelData:', AppState.storyLevelData);
    console.log('  storyLevelCharacters:', AppState.storyLevelData?.storyLevelCharacters);

    if (AppState.selectedPokemonIds.length === 0) {
        return;
    }

    if (!AppState.storyProgressId) {
        console.error('ERROR: storyProgressId is null! Cannot start story level.');
        return;
    }

    const requiredSize = AppState.storyLevelData?.storyLevelCharacters?.length || 1;
    console.log('  requiredSize:', requiredSize);
    console.log('  selectedPokemonIds.length:', AppState.selectedPokemonIds.length);

    if (AppState.selectedPokemonIds.length !== requiredSize) {
        return;
    }

    // Очищаем состояние предыдущей битвы (HP, кулдауны)
    AppState.pokemonMaxHp = {};
    AppState.lastAttackTime = {};
    AppState.lastAttackCooldown = {};
    AppState.pendingSkillCooldown = null;

    try {
        console.log('=== startStoryLevelWithSelectedPokemon: Calling /level/start ===');
        console.log('  storyProgressId:', AppState.storyProgressId);
        console.log('  selectedPokemonIds:', AppState.selectedPokemonIds);

        // Вызываем POST /api/v1/story/{storyProgressId}/level/start с выбранными покемонами
        const response = await fetch(`${API_BASE_URL}/story/${AppState.storyProgressId}/level/start`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                playerPokemonIds: AppState.selectedPokemonIds
            })
        });

        console.log('  Response status:', response.status);
        console.log('  Response ok:', response.ok);

        // Логируем все заголовки
        const headers = {};
        response.headers.forEach((value, key) => {
            headers[key] = value;
            console.log(`  Header ${key}: ${value}`);
        });

        if (!response.ok) {
            const errorData = await response.json().catch(() => ({}));
            console.error('✗ /level/start error:', errorData);
            return;
        }

        const locationHeader = response.headers.get('Location');
        console.log('✓ Location header:', locationHeader);

        if (!locationHeader) {
            console.error('✗ Location header not found in response!');
            return;
        }

        const uuidMatch = locationHeader.match(/[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}/i);

        if (!uuidMatch) {
            console.error('✗ UUID not found in Location header!');
            console.error('  Location header:', locationHeader);
            return;
        }

        const storyLevelProgressId = uuidMatch[0];
        console.log('✓ Extracted storyLevelProgressId:', storyLevelProgressId);

        AppState.storyLevelProgressId = storyLevelProgressId;

        console.log('  Clearing previous game state...');
        disconnectFromGame();
        AppState.gameId = null;
        AppState.gameData = null;
        AppState.playerGamePokemons = [];
        AppState.enemyGamePokemons = [];

        console.log('  Calling connectToStoryGame with Location header...');
        connectToStoryGame(locationHeader, false);
        console.log('  connectToStoryGame called');
    } catch (error) {
        console.error('✗ Error starting story level:', error);
    }
}

// Показ следующего персонажа
function showNextCharacter() {
    if (AppState.currentCharacterIndex < AppState.storyCharacters.length - 1) {
        AppState.currentCharacterIndex++;
        showCurrentCharacter();
    }
}

// Подключение к WebSocket story игры
// locationHeader - полный Location header от сервера (например, http://localhost:8080/ws/story/level/join/{uuid})
// isContinue - флаг продолжения игры
function connectToStoryGame(locationHeader, isContinue = false) {
    console.log('=== connectToStoryGame START ===');
    console.log('  locationHeader:', locationHeader);
    console.log('  isContinue:', isContinue);
    console.log('  storyProgressId:', AppState.storyProgressId);
    console.log('  storyLevelProgressId:', AppState.storyLevelProgressId);

    // Закрываем предыдущее соединение если есть
    disconnectFromGame();

    // Создаем SockJS соединение
    const socket = new SockJS('/ws');
    AppState.stompClient = Stomp.over(socket);

    // Отключаем debug логирование
    AppState.stompClient.debug = (str) => console.log('STOMP:', str);

    AppState.stompClient.connect({}, () => {
        console.log('✓ STOMP connected for story game');

        // 1. СНАЧАЛА подписываемся на /story/level/update/{storyLevelProgressId}
        const updatePath = `/story/level/update/${AppState.storyLevelProgressId}`;
        console.log('  [SUBSCRIBE] Story update path:', updatePath);

        const updateSubscription = AppState.stompClient.subscribe(updatePath, (message) => {
            console.log('=== STORY UPDATE MESSAGE RECEIVED ===');
            try {
                const gameData = JSON.parse(message.body);
                console.log('  Parsed gameData:', gameData);
                handleStoryGameMessage(gameData);
            } catch (error) {
                console.error('✗ Error parsing story game data:', error);
            }
        });
        console.log('✓ Update subscription created:', updateSubscription);

        // 2. Подписываемся на /story/level/move/{storyLevelProgressId}
        const movePath = `/story/level/move/${AppState.storyLevelProgressId}`;
        console.log('  [SUBSCRIBE] Story move path:', movePath);

        const moveSubscription = AppState.stompClient.subscribe(movePath, (message) => {
            console.log('=== STORY MOVE MESSAGE RECEIVED ===');
            try {
                const gameData = JSON.parse(message.body);
                handleStoryGameMessage(gameData);
            } catch (error) {
                console.error('✗ Error parsing story move data:', error);
            }
        });
        console.log('✓ Move subscription created:', moveSubscription);

        console.log('✓ Subscriptions created - now sending join message');

        // 3. ТОЛЬКО ПОСЛЕ подписки отправляем join сообщение на сервер
        // Это добавит покемонов в уровень на бэкенде
        const sendPath = locationHeader
            .replace(/^http[s]?:\/\/[^\/]+/, '')  // убираем http://host:port
            .replace('/ws', '/play');              // заменяем /ws на /play
        console.log('  [SEND] Join message to:', sendPath);

        const joinMessage = {
            playerId: AppState.player.id,
            playerPokemonIdList: AppState.selectedPokemonIds
        };
        console.log('  Join message:', joinMessage);
        AppState.stompClient.send(sendPath, {}, JSON.stringify(joinMessage));
        console.log('✓ Join message sent AFTER subscriptions');

        console.log('=== connectToStoryGame COMPLETE ===');

        // Показываем страницу story-игры
        showStoryGamePage();
    }, (error) => {
        console.error('✗ STOMP connection error:', error);
    });
}

// Обработка сообщений story игры (аналогично обычной игре)
function handleStoryGameMessage(gameData) {
    console.log('=== handleStoryGameMessage ===');
    console.log('  gameData:', gameData);
    console.log('  gameData.type:', gameData?.type);

    // Проверяем тип сообщения
    if (gameData.type === GameMessageType.MOVE || 
        gameData.type === GameMessageType.GAME_MOVE ||
        gameData.type === GameMessageType.STORY_LEVEL_MOVE) {
        console.log('[STORY MOVE] Обработка действия:', gameData);
        handleStoryMoveAction(gameData);
    } else if (gameData.type === GameMessageType.GAME_UPDATE ||
               gameData.type === GameMessageType.STORY_LEVEL_UPDATE) {
        console.log('[STORY UPDATE] Обновление состояния:', gameData);
        handleStoryGameUpdate(gameData);
    } else {
        console.log('[STORY UNKNOWN] Обработка как GAME_UPDATE:', gameData);
        handleStoryGameUpdate(gameData);
    }
}

// Обработка сообщений story игры (аналогично обычной игре)
function handleStoryMoveAction(moveData) {
    console.log('=== handleStoryMoveAction ===', moveData);

    // Данные могут быть в moveData.data или напрямую в moveData
    const data = moveData.data || moveData;
    const attackPokemonId = data.attackPlayerPokemonId || data.attackGamePokemonId;
    const defensePokemonId = data.defensePlayerPokemonId || data.defenseGamePokemonId;
    const skill = data.attackSkill;

    console.log('  attackPokemonId:', attackPokemonId);
    console.log('  defensePokemonId:', defensePokemonId);
    console.log('  skill:', skill);

    const isPlayerAttack = attackPokemonId === AppState.selectedPlayerGamePokemonId ||
                          (AppState.playerGamePokemons && AppState.playerGamePokemons.find(p => p.playerPokemon.id === attackPokemonId));
    const attackerName = isPlayerAttack ? 'Ваш покемон' : 'Соперник';
    const skillName = skill?.name || 'Атака';
    const damage = skill?.harm || 0;
    const heal = skill?.heal || 0;
    const actionMode = data.actionMode || 'NORMAL';

    console.log('  actionMode:', actionMode);
    console.log('handleStoryMoveAction: isPlayerAttack=', isPlayerAttack, 'skillName=', skillName, 'damage=', damage, 'heal=', heal);

    // Увеличиваем счётчик активных анимаций
    AppState.activeAnimations++;
    console.log('activeAnimations++:', AppState.activeAnimations);

    // Показываем анимацию атаки
    if (attackPokemonId && defensePokemonId && skill) {
        console.log('Calling animateSkillAttack with:', attackPokemonId, defensePokemonId, skill);
        animateSkillAttack(attackPokemonId, defensePokemonId, skill);
    }

    // Добавляем запись в журнал story-битвы
    if (isPlayerAttack) {
        const modeText = actionMode === 'ULTIMATE' ? '⚡ ULTIMATE ' : '';
        addStoryBattleLog(`⚔️ ${modeText}Вы использовали ${skillName}!`, 'player-action');
        if (damage > 0) addStoryBattleLog(`💥 Урон: ${damage}`, 'damage');
        if (heal > 0) addStoryBattleLog(`💚 Лечение: ${heal}`, 'heal');
    } else {
        const modeText = actionMode === 'ULTIMATE' ? '⚡ ULTIMATE ' : '';
        addStoryBattleLog(`🛡️ ${modeText}${attackerName} использовал ${skillName}!`, 'enemy-action');
        if (damage > 0) addStoryBattleLog(`💥 Урон: ${damage}`, 'damage');
        if (heal > 0) addStoryBattleLog(`💚 Лечение: ${heal}`, 'heal');
    }

    // Разблокируем кнопки после анимации
    setTimeout(() => {
        AppState.activeAnimations--;
        console.log('activeAnimations--:', AppState.activeAnimations);
        if (AppState.activeAnimations <= 0) {
            AppState.activeAnimations = 0;
            enableStorySkillButtons();
            console.log('Story skill buttons enabled');
        }
    }, 3000);

    // Устанавливаем кулдаун для атакующего покемона игрока ПОСЛЕ атаки (СРАЗУ, не в setTimeout)
    if (isPlayerAttack && attackPokemonId && AppState.pendingSkillCooldown) {
        const pokemonId = attackPokemonId;
        AppState.lastAttackTime[pokemonId] = Date.now();
        AppState.lastAttackCooldown[pokemonId] = AppState.pendingSkillCooldown;
        console.log('[COOLDOWN SET] pokemonId:', pokemonId, 'cooldown:', AppState.pendingSkillCooldown, 'ms');
        AppState.pendingSkillCooldown = null;
    }
}

// Обработка обновления story-игры
async function handleStoryGameUpdate(gameData) {
    console.log('=== handleStoryGameUpdate ===', gameData);

    const actualData = gameData.data || gameData;
    AppState.gameData = actualData;

    // Проверяем статус игры
    if (actualData.game && actualData.game.status === 'FINISHED') {
        console.log('Story game is FINISHED');
        handleStoryGameFinished(actualData.game);
        return;
    }

    // Проверяем статус story level
    if (actualData.storyLevelProgress && actualData.storyLevelProgress.status === 'WIN') {
        console.log('Story level WIN');
        handleStoryLevelFinished('WIN');
        return;
    } else if (actualData.storyLevelProgress && actualData.storyLevelProgress.status === 'LOOSE') {
        console.log('Story level LOOSE');
        handleStoryLevelFinished('LOOSE');
        return;
    }

    // Отрисовываем поле битвы для story-режима
    if (actualData.storyLevelProgress && actualData.storyLevelProgress.storyLevelPokemonList) {
        console.log('[STORY RENDER] Rendering from storyLevelPokemonList');
        await renderStoryGameField(actualData.storyLevelProgress.storyLevelPokemonList, actualData.storyLevelProgress);
    }
    // Fallback для обычного режима (если вдруг придёт game)
    else if (actualData.game && actualData.game.gamePokemonDTOList) {
        console.log('[STORY RENDER] Rendering from game.gamePokemonDTOList');
        await renderStoryGameField(actualData.game.gamePokemonDTOList, actualData.game);
    }
}

// Отрисовка поля битвы для story-игры
async function renderStoryGameField(storyLevelPokemonList, storyLevelProgress) {
    console.log('=== renderStoryGameField ===', storyLevelPokemonList);
    console.log('  storyLevelProgress:', storyLevelProgress);

    const playerId = AppState.player?.id;
    const playerGamePokemons = [];
    const enemyGamePokemons = [];

    // storyLevelPokemonList имеет структуру:
    // [{ playerPokemon: {...}, hp: number, ultimateAmt: number, normalAmt: number }]
    storyLevelPokemonList.forEach(storyPokemon => {
        const pokemon = storyPokemon.playerPokemon;
        const isPlayer = pokemon && pokemon.playerId === playerId;

        // Сохраняем начальное HP покемона (при первом получении)
        if (pokemon?.id && !AppState.pokemonMaxHp[pokemon.id]) {
            AppState.pokemonMaxHp[pokemon.id] = storyPokemon.hp || 1000;
            console.log(`  [STORY] Saved initial HP for ${pokemon.name}: ${AppState.pokemonMaxHp[pokemon.id]}`);
        }

        // Создаём объект в формате, совместимом с остальным кодом
        const gamePokemon = {
            id: pokemon?.id, // Используем playerPokemon.id как идентификатор
            playerPokemon: pokemon,
            hp: storyPokemon.hp || pokemon?.hp || 0,
            ultimateAmt: storyPokemon.ultimateAmt || 0,
            normalAmt: storyPokemon.normalAmt || 0
        };

        if (isPlayer) {
            playerGamePokemons.push(gamePokemon);
        } else {
            enemyGamePokemons.push(gamePokemon);
        }
    });

    AppState.playerGamePokemons = playerGamePokemons;
    AppState.enemyGamePokemons = enemyGamePokemons;

    console.log('Story player game pokemons:', playerGamePokemons.length);
    console.log('Story enemy game pokemons:', enemyGamePokemons.length);

    // Отрисовываем покемонов в story-контейнеры
    renderPokemonSide(elements.storyPlayerPokemonsContainer, playerGamePokemons, true);
    renderPokemonSide(elements.storyEnemyPokemonsContainer, enemyGamePokemons, false);
}

// Обработка завершения story-игры
function handleStoryGameFinished(game) {
    console.log('=== handleStoryGameFinished ===', game);
    const winnerId = game.winnerPlayerDTO?.id;
    const playerId = AppState.player?.id;
    const isVictory = winnerId && playerId && String(winnerId) === String(playerId);

    if (isVictory) {
        console.log('🏆 Story VICTORY');
        elements.victoryModal.classList.remove('hidden');
    } else {
        console.log('💀 Story DEFEAT');
        elements.defeatModal.classList.remove('hidden');
    }
}

// Воспроизведение фраз покемонов соперника по очереди
function playEnemyFinishPhrases(status) {
    console.log('=== playEnemyFinishPhrases ===', status);
    
    // Получаем фразу в зависимости от результата
    const phraseKey = status === 'WIN' ? 'finishWinPhrase' : 'finishFailPhrase';
    
    // Сопоставляем покемонов соперника с персонажами по playerPokemon.id
    const enemyPokemonsWithPhrases = AppState.enemyGamePokemons
        .map(enemyPokemon => {
            const character = AppState.storyCharacters.find(
                c => c.playerPokemon?.id === enemyPokemon.playerPokemon?.id
            );
            return {
                pokemon: enemyPokemon,
                character: character,
                phrase: character ? character[phraseKey] : null
            };
        })
        .filter(item => item.phrase); // Оставляем только тех, у кого есть фраза
    
    console.log('Enemy pokemons with phrases:', enemyPokemonsWithPhrases.length);
    
    if (enemyPokemonsWithPhrases.length === 0) {
        console.log('No phrases to play');
        return;
    }
    
    // Создаём оверлей для отображения диалога
    const overlay = document.createElement('div');
    overlay.className = 'story-dialogue-overlay';
    overlay.style.cssText = `
        position: fixed;
        top: 0;
        left: 0;
        width: 100%;
        height: 100%;
        background: rgba(0, 0, 0, 0.7);
        display: flex;
        justify-content: center;
        align-items: flex-end;
        z-index: 10000;
        pointer-events: none;
    `;
    
    const dialogueBox = document.createElement('div');
    dialogueBox.style.cssText = `
        background: linear-gradient(to bottom, #2a2a2a, #1a1a1a);
        border: 3px solid #ffd700;
        border-radius: 15px;
        padding: 20px 30px;
        margin-bottom: 50px;
        max-width: 600px;
        min-width: 400px;
        box-shadow: 0 10px 30px rgba(255, 215, 0, 0.3);
    `;
    
    const characterName = document.createElement('div');
    characterName.id = 'phrase-character-name';
    characterName.style.cssText = `
        color: #ffd700;
        font-size: 20px;
        font-weight: bold;
        margin-bottom: 10px;
        text-align: center;
    `;
    
    const phraseText = document.createElement('div');
    phraseText.id = 'phrase-text';
    phraseText.style.cssText = `
        color: #ffffff;
        font-size: 16px;
        line-height: 1.5;
        text-align: center;
    `;
    
    dialogueBox.appendChild(characterName);
    dialogueBox.appendChild(phraseText);
    overlay.appendChild(dialogueBox);
    document.body.appendChild(overlay);
    
    // Последовательно показываем фразы
    let currentIndex = 0;
    
    function showNextPhrase() {
        if (currentIndex >= enemyPokemonsWithPhrases.length) {
            // Все фразы показаны - закрываем оверлей
            setTimeout(() => {
                overlay.remove();
            }, 500);
            return;
        }
        
        const item = enemyPokemonsWithPhrases[currentIndex];
        const pokemonName = item.character.playerPokemon.name;
        const phrase = item.phrase;
        
        console.log(`Phrase ${currentIndex + 1}/${enemyPokemonsWithPhrases.length}: ${pokemonName} says "${phrase}"`);
        
        characterName.textContent = pokemonName;
        phraseText.textContent = phrase;
        
        currentIndex++;
        
        // Показываем фразу 3 секунды, затем следующую
        setTimeout(showNextPhrase, 3000);
    }
    
    // Начинаем показ фраз
    showNextPhrase();
}

// Обработка завершения story-уровня
function handleStoryLevelFinished(status) {
    console.log('=== handleStoryLevelFinished ===', status);

    // 1. Разрываем WS соединение
    disconnectFromGame();
    console.log('WebSocket disconnected after level finish');

    // 2. Сохраняем статус для последующего вызова nextLevel
    AppState.lastStoryLevelStatus = status;

    // 3. Проигрываем фразы покемонов соперника
    playEnemyFinishPhrases(status);

    // 4. Показываем модальное окно с задержкой (после фраз)
    setTimeout(() => {
        if (status === 'WIN') {
            console.log('🏆 Story Level VICTORY');
            // Обновляем текст в модальном окне
            const victoryTitle = document.querySelector('#victory-modal .modal-title');
            const victoryText = document.querySelector('#victory-modal .result-text');
            if (victoryTitle) victoryTitle.textContent = '🎉 ПОБЕДА! 🎉';
            if (victoryText) victoryText.textContent = 'Вы прошли этот уровень истории!';

            elements.victoryModal.classList.remove('hidden');
        } else {
            console.log('💀 Story Level DEFEAT');
            // Обновляем текст в модальном окне
            const defeatTitle = document.querySelector('#defeat-modal .modal-title');
            const defeatText = document.querySelector('#defeat-modal .result-text');
            if (defeatTitle) defeatTitle.textContent = '😔 ПОРАЖЕНИЕ 😔';
            if (defeatText) defeatText.textContent = 'Вы не прошли этот уровень. Попробуйте снова!';

            elements.defeatModal.classList.remove('hidden');
        }
    }, AppState.enemyGamePokemons.length * 3000 + 500);
}

// Присоединение к существующей истории (заглушка)
async function joinStory(storyId) {
    try {
        console.log('Joining existing story:', storyId);
    } catch (error) {
        console.error('Join story error:', error);
    }
}

// Подключение к WebSocket и отправка сообщения о присоединении к игре
function connectToGameAndJoin(gameId, locationHeader, playerPokemonIdList) {
    if (!gameId) {
        console.error('gameId is null or undefined!');
        return;
    }
    
    console.log('[connectToGameAndJoin] gameId:', gameId);
    console.log('[connectToGameAndJoin] locationHeader:', locationHeader);
    console.log('[connectToGameAndJoin] playerPokemonIdList:', playerPokemonIdList);
    
    // Закрываем предыдущее соединение если есть
    disconnectFromGame();

    // Создаем SockJS соединение
    const socket = new SockJS('/ws');
    AppState.stompClient = Stomp.over(socket);

    // Отключаем debug логирование
    AppState.stompClient.debug = (str) => console.log('STOMP:', str);

    AppState.stompClient.connect({}, () => {
        console.log('STOMP connected');

        // СНАЧАЛА подписываемся на обновления игры
        const updatePath = `${GAME_WS_CONTROLLER.GAME_UPDATE_PATH}${gameId}`;
        console.log('[SUBSCRIBE] Полный путь подписки:', updatePath);
        
        const subscription = AppState.stompClient.subscribe(updatePath, (message) => {
            try {
                const gameData = JSON.parse(message.body);
                console.log('[GAME UPDATE] Получены данные:', gameData);
                handleGameMessage(gameData);
            } catch (error) {
                console.error('[GAME UPDATE] Error parsing game data:', error);
            }
        });
        
        console.log('[SUBSCRIBE] Subscription created:', subscription);
        console.log('Subscribed to:', updatePath);

        // ЗАТЕМ отправляем сообщение о присоединении к игре
        const joinPath = locationHeader
            ? locationHeader.replace(/^http[s]?:\/\/[^\/]+/, '').replace('/ws', '/play')
            : `${GAME_WS_CONTROLLER.APP_PREFIX}${GAME_WS_CONTROLLER.JOIN_GAME_PATH.replace('{gameId}', gameId)}`;

        console.log('[JOIN] Полный путь отправки:', joinPath);

        const joinMessage = {
            playerId: AppState.player.id,
            playerPokemonIdList: playerPokemonIdList
        };

        console.log('Sending join message:', joinMessage);
        AppState.stompClient.send(joinPath, {}, JSON.stringify(joinMessage));

        // Показываем страницу игры
        showGamePage();
    }, (error) => {
        console.error('STOMP connection error:', error);
    });
}

// Отключение от WebSocket игры
function disconnectFromGame() {
    // Очищаем все анимации скиллов
    clearAllSkillAnimations();
    
    if (AppState.stompClient) {
        AppState.stompClient.disconnect(() => {
            console.log('STOMP disconnected');
        });
        AppState.stompClient = null;
    }
}

// Очистка всех анимаций скиллов
function clearAllSkillAnimations() {
    // Удаляем все элементы анимации
    document.querySelectorAll('.skill-projectile').forEach(el => el.remove());
    // Удаляем все индикаторы кулдауна
    document.querySelectorAll('.cooldown-indicator').forEach(el => el.remove());
    console.log('Cleared all skill animations');
}

// Обработка сообщений от сервера (MOVE и GAME_UPDATE)
async function handleGameMessage(gameData) {
    console.log('=== Game Message Received ===', gameData);

    // Проверяем тип сообщения
    if (gameData.type === GameMessageType.MOVE || gameData.type === GameMessageType.GAME_MOVE) {
        // Сообщение о действии (атака игрока или компьютера)
        console.log('[MOVE/GAME_MOVE] Обработка действия:', gameData);
        handleMoveAction(gameData);
    } else if (gameData.type === GameMessageType.GAME_UPDATE) {
        // Сообщение об обновлении состояния игры
        console.log('[GAME_UPDATE] Обновление состояния:', gameData);
        await handleGameUpdate(gameData);
    } else {
        // Неизвестный тип - обрабатываем как GAME_UPDATE для обратной совместимости
        console.log('[UNKNOWN] Обработка как GAME_UPDATE:', gameData);
        await handleGameUpdate(gameData);
    }
}

// Обработка действия (атака игрока/компьютера)
function handleMoveAction(moveData) {
    console.log('=== Move Action ===', moveData);
    console.log('  moveData.type:', moveData.type);
    console.log('  moveData.data:', moveData.data);

    // Данные могут быть в moveData.data (обёртка от сервера) или напрямую в moveData
    const data = moveData.data || moveData;
    
    console.log('  Extracted data:', data);
    console.log('  data.attackPlayerPokemonId:', data.attackPlayerPokemonId);
    console.log('  data.attackGamePokemonId:', data.attackGamePokemonId);
    console.log('  data.defensePlayerPokemonId:', data.defensePlayerPokemonId);
    console.log('  data.defenseGamePokemonId:', data.defenseGamePokemonId);
    console.log('  data.attackSkill:', data.attackSkill);

    // Определяем, кто атаковал
    const attackPokemonId = data.attackPlayerPokemonId || data.attackGamePokemonId;
    const defensePokemonId = data.defensePlayerPokemonId || data.defenseGamePokemonId;
    const skill = data.attackSkill;

    console.log('  Final attackPokemonId:', attackPokemonId);
    console.log('  Final defensePokemonId:', defensePokemonId);
    console.log('  Final skill:', skill);

    const isPlayerAttack = attackPokemonId === AppState.selectedPlayerGamePokemonId ||
                          (AppState.playerGamePokemons && AppState.playerGamePokemons.find(p => p.playerPokemon.id === attackPokemonId));
    const attackerName = isPlayerAttack ? 'Ваш покемон' : 'Соперник';
    const skillName = skill?.name || 'Атака';
    const damage = skill?.harm || 0;
    const heal = skill?.heal || 0;

    console.log('handleMoveAction: isPlayerAttack=', isPlayerAttack, 'skillName=', skillName, 'damage=', damage, 'heal=', heal);

    // Увеличиваем счётчик активных анимаций
    AppState.activeAnimations++;
    console.log('activeAnimations++:', AppState.activeAnimations);

    // Показываем анимацию атаки с изображением скилла
    if (attackPokemonId && defensePokemonId && skill) {
        console.log('Calling animateSkillAttack with:', attackPokemonId, defensePokemonId, skill);
        animateSkillAttack(attackPokemonId, defensePokemonId, skill);
    } else {
        console.warn('Missing attack data, using fallback animation');
        console.warn('  attackPokemonId:', attackPokemonId);
        console.warn('  defensePokemonId:', defensePokemonId);
        console.warn('  skill:', skill);
        // Старая анимация для обратной совместимости
        showAttackAnimation(isPlayerAttack ? 'player' : 'enemy', skillName);
    }

    // Добавляем запись в журнал боя
    if (isPlayerAttack) {
        addBattleLog(`⚔️ Вы использовали ${skillName}!`, 'player-action');
        if (damage > 0) {
            addBattleLog(`💥 Урон: ${damage}`, 'damage');
        }
        if (heal > 0) {
            addBattleLog(`💚 Лечение: ${heal}`, 'heal');
        }
    } else {
        addBattleLog(`🛡️ ${attackerName} использовал ${skillName}!`, 'enemy-action');
        if (damage > 0) {
            addBattleLog(`💥 Урон: ${damage}`, 'damage');
        }
        if (heal > 0) {
            addBattleLog(`💚 Лечение: ${heal}`, 'heal');
        }
    }

    // Если это был ход компьютера и есть активные анимации, ждём завершения
    if (!isPlayerAttack && AppState.activeAnimations > 1) {
        console.log('Computer move while animations active, waiting...');
    }

    // Устанавливаем кулдаун для атакующего покемона игрока ПОСЛЕ атаки (СРАЗУ)
    if (isPlayerAttack && attackPokemonId && AppState.pendingSkillCooldown) {
        const pokemonId = attackPokemonId;
        AppState.lastAttackTime[pokemonId] = Date.now();
        AppState.lastAttackCooldown[pokemonId] = AppState.pendingSkillCooldown;
        console.log('[COOLDOWN SET] pokemonId:', pokemonId, 'cooldown:', AppState.pendingSkillCooldown, 'ms');
        AppState.pendingSkillCooldown = null;
    }
}

// Показ анимации атаки
function showAttackAnimation(attacker, skillName) {
    console.log('showAttackAnimation:', attacker, skillName);
    
    const attackerImg = attacker === 'player' ? elements.playerPokemonImg : elements.enemyPokemonImg;
    const targetImg = attacker === 'player' ? elements.enemyPokemonImg : elements.playerPokemonImg;
    
    // Получаем изображение скилла
    const skillImageUrl = getSkillImageByName(skillName);
    const placeholderSkill = 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"%3E%3Ccircle cx="50" cy="50" r="40" fill="%23ffeb3b" stroke="%23f57f17" stroke-width="3"/%3E%3Ctext x="50" y="60" text-anchor="middle" fill="%23f57f17" font-size="40"%3E⚡%3C/text%3E%3C/svg%3E';
    
    // Создаём элемент анимации
    const animEl = document.createElement('img');
    animEl.src = skillImageUrl || placeholderSkill;
    animEl.className = 'skill-animation';
    animEl.style.cssText = `
        position: absolute;
        width: 80px;
        height: 80px;
        z-index: 100;
        transition: all 1.5s ease-in-out;
        opacity: 0;
        pointer-events: none;
        filter: drop-shadow(0 0 10px rgba(255, 235, 59, 0.8));
    `;
    
    // Позиционируем у атакующего
    const attackerRect = attackerImg.getBoundingClientRect();
    const battleContainer = document.querySelector('.game-battle-container');
    if (!battleContainer) {
        console.error('Battle container not found');
        return;
    }
    const containerRect = battleContainer.getBoundingClientRect();
    
    const startX = attackerRect.left - containerRect.left + attackerRect.width/2 - 40;
    const startY = attackerRect.top - containerRect.top + attackerRect.height/2 - 40;
    
    animEl.style.left = startX + 'px';
    animEl.style.top = startY + 'px';
    
    battleContainer.appendChild(animEl);
    
    console.log('Animation start:', {x: startX, y: startY});
    
    // Анимация полёта к цели
    setTimeout(() => {
        animEl.style.opacity = '1';
        const targetRect = targetImg.getBoundingClientRect();
        const endX = targetRect.left - containerRect.left + targetRect.width/2 - 40;
        const endY = targetRect.top - containerRect.top + targetRect.height/2 - 40;
        animEl.style.left = endX + 'px';
        animEl.style.top = endY + 'px';
        animEl.style.transform = 'scale(1.5) rotate(360deg)';
        console.log('Animation flying to:', {x: endX, y: endY});
    }, 50);
    
    // Удаляем анимацию и уменьшаем счётчик через 3 секунды
    setTimeout(() => {
        console.log('Animation complete, removing element');
        if (animEl.parentNode) {
            animEl.remove();
        }
        
        // Уменьшаем счётчик активных анимаций
        AppState.activeAnimations--;
        console.log('activeAnimations--:', AppState.activeAnimations);
        
        // Разблокируем кнопки только когда все анимации завершены
        if (AppState.activeAnimations <= 0) {
            AppState.activeAnimations = 0;
            enableSkillButtons();
            AppState.isPlayerTurn = true;
            console.log('All animations complete, buttons enabled');
        }
    }, 3000);
}

// Обработка обновления игры
async function handleGameUpdate(gameData) {
    console.log('=== Game Update Received ===', gameData);

    // Данные могут быть в gameData.data (обёртка от сервера)
    const actualData = gameData.data || gameData;
    AppState.gameData = actualData;

    // Проверяем статус игры
    if (actualData.game && actualData.game.status === 'FINISHED') {
        console.log('Game is FINISHED');
        handleGameFinished(actualData.game);
        return;
    }

    // Обновляем статус
    if (actualData.game) {
        updateGameStatus(actualData.game);
    }

    // Отрисовываем поле битвы с покемонами
    // Данные в game.gamePokemonDTOList
    if (actualData.game && actualData.game.gamePokemonDTOList) {
        await renderGameField(actualData.game.gamePokemonDTOList, actualData.game);
    }
}

// Отрисовка поля битвы с поддержкой N×N
async function renderGameField(gamePokemonDTOList, game) {
    console.log('=== renderGameField ===', gamePokemonDTOList);
    
    // playerId текущего игрока
    const playerId = AppState.player?.id;
    console.log('Current playerId:', playerId);
    
    // Разделяем покемонов на игрока и соперника по playerId
    const playerGamePokemons = [];
    const enemyGamePokemons = [];
    
    gamePokemonDTOList.forEach(gamePokemon => {
        const pokemon = gamePokemon.playerPokemon;
        const isPlayer = pokemon && pokemon.playerId === playerId;
        
        console.log(`Pokemon: ${pokemon?.name}, playerId: ${pokemon?.playerId}, isPlayer: ${isPlayer}`);
        
        if (isPlayer) {
            playerGamePokemons.push(gamePokemon);
        } else {
            enemyGamePokemons.push(gamePokemon);
        }
    });
    
    AppState.playerGamePokemons = playerGamePokemons;
    AppState.enemyGamePokemons = enemyGamePokemons;
    
    console.log('Player game pokemons:', playerGamePokemons.length);
    console.log('Enemy game pokemons:', enemyGamePokemons.length);
    
    // Отрисовываем покемонов
    renderPokemonSide(elements.playerPokemonsContainer, playerGamePokemons, true);
    renderPokemonSide(elements.enemyPokemonsContainer, enemyGamePokemons, false);
}

// Отрисовка стороны покемонов (игрок или соперник)
function renderPokemonSide(container, gamePokemonDTOList, isPlayer) {
    console.log('[renderPokemonSide] START', {
        containerId: container?.id,
        gamePokemonDTOList: gamePokemonDTOList,
        isPlayer: isPlayer
    });

    if (!container) {
        console.error('[renderPokemonSide] Container is null!');
        return;
    }

    container.innerHTML = '';

    if (!gamePokemonDTOList || gamePokemonDTOList.length === 0) {
        console.warn('[renderPokemonSide] No pokemons to render');
        return;
    }

    gamePokemonDTOList.forEach((gamePokemon, index) => {
        console.log(`[renderPokemonSide] Rendering pokemon #${index}:`, gamePokemon);
        const pokemon = gamePokemon.playerPokemon;
        console.log(`[renderPokemonSide] Pokemon data:`, pokemon);

        if (!pokemon) {
            console.warn(`[renderPokemonSide] No playerPokemon in gamePokemon #${index}`);
            return;
        }

        const hp = gamePokemon.hp || 0;
        const maxHp = AppState.pokemonMaxHp[pokemon?.id] || 1000;
        const isAlive = hp > 0;
        const isActive = gamePokemon.active !== false;
        const isSelected = AppState.selectedPlayerGamePokemonId === pokemon?.id ||
                          AppState.selectedEnemyGamePokemonId === pokemon?.id;

        const card = document.createElement('div');
        card.className = 'pokemon-battle-card';
        card.dataset.pokemonId = pokemon?.id || '';
        if (isSelected) card.classList.add('selected');
        if (!isAlive) card.classList.add('dead');
        if (!isActive && isAlive) card.classList.add('inactive');

        const canClick = isPlayer ? isAlive : (isAlive && AppState.selectedPlayerGamePokemonId && AppState.isSelectingTarget);
        if (canClick) card.classList.add('clickable');

        const hpPercent = (hp / maxHp) * 100;
        const imageUrl = getPokemonImageFromName(pokemon?.imageName);
        const placeholderImage = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAxMDAgMTAwIj48Y2lyY2xlIGN4PSI1MCIgY3k9IjUwIiByPSI0NSIgZmlsbD0iI2ZmM2UzZSIgc3Ryb2tlPSIjMmMzZTUwIiBzdHJva2Utd2lkdGg9IjMiLz48Y2lyY2xlIGN4PSI1MCIgY3k9IjUwIiByPSIxNSIgZmlsbD0iIzJjM2U1MCIvPjxsaW5lIHgxPSI1IiB5MT0iNTAiIHgyPSI5NSIgeTI9IjUwIiBzdHJva2U9IiMyYzNlNTAiIHN0cm9rZS13aWR0aD0iMyIvPjwvc3ZnPg==';

        card.innerHTML = `
            <div class="pokemon-battle-avatar">
                <img src="${imageUrl || placeholderImage}" alt="${pokemon?.name || 'Unknown'}" onerror="this.src='${placeholderImage}'">
            </div>
            <div class="pokemon-battle-info">
                <div class="pokemon-battle-name">${pokemon?.name || 'Unknown'}</div>
                <div class="pokemon-battle-hp-bar">
                    <div class="pokemon-battle-hp-fill" style="width: ${hpPercent}%"></div>
                </div>
                <div class="pokemon-battle-hp-text">${hp}/${maxHp}</div>
            </div>
            ${!isAlive ? '<div class="dead-overlay">💀</div>' : ''}
            ${!isActive && isAlive ? '<div class="cooldown-overlay">⏳</div>' : ''}
        `;

        card.style.cssText = `
            position: relative;
            padding: 10px;
            margin: 8px;
            border: 3px solid ${isSelected ? '#3b4cca' : (isAlive ? '#ddd' : '#666')};
            border-radius: 8px;
            background: ${isSelected ? '#e8f0fe' : 'white'};
            opacity: ${isAlive ? 1 : 0.5};
            cursor: ${canClick ? 'pointer' : 'default'};
            transition: all 0.2s;
            width: 140px;
            text-align: center;
        `;

        if (canClick) {
            card.addEventListener('click', () => {
                // Определяем контекст: story-игра или обычная
                const isStoryGame = !elements.storyGamePage.classList.contains('hidden');
                
                if (isPlayer) {
                    if (isStoryGame) {
                        selectStoryPlayerPokemon(gamePokemon);
                    } else {
                        selectPlayerPokemon(gamePokemon);
                    }
                } else {
                    if (isStoryGame) {
                        selectStoryEnemyPokemon(pokemon);
                    } else {
                        selectEnemyPokemon(pokemon);
                    }
                }
            });
        }

        container.appendChild(card);
        console.log(`[renderPokemonSide] Appended card #${index} to container`);
    });

    console.log('[renderPokemonSide] END - Rendered', gamePokemonDTOList.length, 'pokemons to container', container.id);
}

// Выбор покемона игрока
function selectPlayerPokemon(gamePokemonDTO) {
    console.log('selectPlayerPokemon:', gamePokemonDTO);
    
    if (!gamePokemonDTO || !gamePokemonDTO.playerPokemon) {
        console.warn('No pokemon provided');
        return;
    }
    
    const pokemon = gamePokemonDTO.playerPokemon;
    
    if (AppState.selectedPlayerGamePokemonId === pokemon.id) {
        // Уже выбран - снимаем выбор
        AppState.selectedPlayerGamePokemonId = null;
        AppState.isSelectingTarget = false;
        AppState.availableSkills = [];
        elements.battleSkills.innerHTML = '';
        elements.skillsHint.textContent = 'Выберите своего покемона, затем покемона соперника';
    } else {
        // Выбираем нового
        AppState.selectedPlayerGamePokemonId = pokemon.id;
        AppState.isSelectingTarget = true;
        AppState.selectedEnemyGamePokemonId = null;
        
        // Загружаем скиллы для этого покемона
        loadBattleSkillsForGamePokemon(gamePokemonDTO);
        
        elements.skillsHint.textContent = 'Теперь выберите покемона соперника для атаки';
    }
    
    // Перерисовываем поле
    renderGameField(AppState.playerGamePokemons.concat(AppState.enemyGamePokemons), AppState.gameData?.game);
}

// Выбор покемона соперника
function selectEnemyPokemon(pokemon) {
    console.log('selectEnemyPokemon:', pokemon);
    console.log('selectedPlayerGamePokemonId:', AppState.selectedPlayerGamePokemonId);
    console.log('isSelectingTarget:', AppState.isSelectingTarget);
    
    if (!AppState.selectedPlayerGamePokemonId) {
        console.warn('No player pokemon selected');
        elements.skillsHint.textContent = 'Сначала выберите своего покемона';
        return;
    }
    
    if (AppState.selectedEnemyGamePokemonId === pokemon.id) {
        // Уже выбран - снимаем выбор
        AppState.selectedEnemyGamePokemonId = null;
        elements.skillsHint.textContent = 'Выберите покемона соперника для атаки';
    } else {
        // Выбираем новую цель
        AppState.selectedEnemyGamePokemonId = pokemon.id;
        console.log('Enemy selected:', AppState.selectedEnemyGamePokemonId);
        elements.skillsHint.textContent = 'Выберите скилл для атаки';

        // Отрисовываем скиллы
        renderBattleSkillsForSelection();
    }

    // Перерисовываем поле
    renderGameField(AppState.playerGamePokemons.concat(AppState.enemyGamePokemons), AppState.gameData?.game);
}

// Выбор покемона игрока в story-игре
function selectStoryPlayerPokemon(gamePokemonDTO) {
    console.log('selectStoryPlayerPokemon:', gamePokemonDTO);

    if (!gamePokemonDTO || !gamePokemonDTO.playerPokemon) {
        console.warn('No pokemon provided');
        return;
    }

    const pokemon = gamePokemonDTO.playerPokemon;

    if (AppState.selectedPlayerGamePokemonId === pokemon.id) {
        AppState.selectedPlayerGamePokemonId = null;
        AppState.isSelectingTarget = false;
        AppState.availableSkills = [];
        elements.storyBattleSkills.innerHTML = '';
        elements.storySkillsHint.textContent = 'Выберите своего покемона, затем покемона соперника';
    } else {
        AppState.selectedPlayerGamePokemonId = pokemon.id;
        AppState.isSelectingTarget = true;
        AppState.selectedEnemyGamePokemonId = null;
        loadStoryBattleSkillsForGamePokemon(gamePokemonDTO);
        elements.storySkillsHint.textContent = 'Теперь выберите покемона соперника для атаки';
    }

    renderStoryGameField(AppState.playerGamePokemons.concat(AppState.enemyGamePokemons), AppState.gameData?.storyLevelProgress);
}

// Выбор покемона соперника в story-игре
function selectStoryEnemyPokemon(pokemon) {
    console.log('selectStoryEnemyPokemon:', pokemon);

    if (!AppState.selectedPlayerGamePokemonId) {
        console.warn('No player pokemon selected');
        elements.storySkillsHint.textContent = 'Сначала выберите своего покемона';
        return;
    }

    if (AppState.selectedEnemyGamePokemonId === pokemon.id) {
        AppState.selectedEnemyGamePokemonId = null;
        elements.storySkillsHint.textContent = 'Выберите покемона соперника для атаки';
    } else {
        AppState.selectedEnemyGamePokemonId = pokemon.id;
        console.log('Story enemy selected:', AppState.selectedEnemyGamePokemonId);
        elements.storySkillsHint.textContent = 'Выберите скилл для атаки';
        renderStoryBattleSkillsForSelection();
    }

    renderStoryGameField(AppState.playerGamePokemons.concat(AppState.enemyGamePokemons), AppState.gameData?.storyLevelProgress);
}

// Загрузка скиллов для story-битвы
async function loadStoryBattleSkillsForGamePokemon(gamePokemonDTO) {
    const pokemon = gamePokemonDTO.playerPokemon;
    console.log('loadStoryBattleSkillsForGamePokemon:', pokemon);

    AppState.currentBattlePokemon = pokemon;
    const defaultSkills = pokemon?.defaultSkills || [];

    try {
        const playerId = AppState.player?.id;
        if (playerId) {
            const response = await fetch(`${API_BASE_URL}/player/${playerId}/skill`);
            if (response.ok) {
                const playerSkills = await response.json();
                const playerNewSkills = (playerSkills || []).filter(s => s.status === 'NEW');
                AppState.availableSkills = [
                    ...defaultSkills,
                    ...playerNewSkills.map(s => ({ id: s.id, ...s.skill }))
                ];
                renderStoryBattleSkillsForSelection();
            } else {
                AppState.availableSkills = defaultSkills;
                renderStoryBattleSkillsForSelection();
            }
        } else {
            AppState.availableSkills = defaultSkills;
            renderStoryBattleSkillsForSelection();
        }
    } catch (error) {
        console.error('Error loading player skills:', error);
        AppState.availableSkills = defaultSkills;
        renderStoryBattleSkillsForSelection();
    }
}

// Отрисовка скиллов для story-битвы
function renderStoryBattleSkillsForSelection() {
    elements.storyBattleSkills.innerHTML = '';

    if (!AppState.selectedEnemyGamePokemonId) {
        elements.storySkillsHint.textContent = 'Сначала выберите покемона соперника';
        return;
    }

    const attackingPokemon = AppState.playerGamePokemons.find(
        p => p.playerPokemon.id === AppState.selectedPlayerGamePokemonId
    );

    if (!attackingPokemon) {
        elements.storySkillsHint.textContent = 'Покемон не найден';
        return;
    }

    const normalAmt = attackingPokemon.normalAmt || 0;
    const ultimateAmt = attackingPokemon.ultimateAmt || 0;
    const pokemonId = attackingPokemon.playerPokemon.id;
    const lastAttack = AppState.lastAttackTime[pokemonId];
    const lastCooldown = AppState.lastAttackCooldown[pokemonId];
    const currentTime = Date.now();

    let timeUntilCooldownEnds = 0;
    let isOnCooldown = false;
    let isUltimateAvailable = false;

    if (lastAttack && lastCooldown) {
        timeUntilCooldownEnds = (lastAttack + lastCooldown) - currentTime;
        isOnCooldown = timeUntilCooldownEnds > 0;
    }

    // ULTIMATE доступен только если: normalAmt > 3 И ultimateAmt < 3 И кулдаун ещё не прошёл
    if (normalAmt > 3 && ultimateAmt < 3 && isOnCooldown) {
        isUltimateAvailable = true;
    }

    console.log('Story Pokemon attack status:', {
        name: attackingPokemon.playerPokemon.name,
        normalAmt,
        ultimateAmt,
        isOnCooldown,
        timeUntilCooldownEnds: Math.round(timeUntilCooldownEnds),
        isUltimateAvailable
    });

    // Блокируем выбор если на кулдауне И это не ULTIMATE
    if (isOnCooldown && !isUltimateAvailable) {
        elements.storySkillsHint.textContent = `⏳ Кулдаун... ${(timeUntilCooldownEnds / 1000).toFixed(1)}с`;
        AppState.availableSkills.forEach(skill => {
            const card = document.createElement('div');
            card.className = 'skill-card';
            card.style.cssText = `
                padding: 10px; margin: 5px; border: 2px solid #666;
                border-radius: 6px; cursor: not-allowed; opacity: 0.5;
                display: inline-block; position: relative;
            `;
            card.innerHTML = `
                <div class="skill-name">${skill.name}</div>
                <div class="skill-stats">
                    ${skill.harm ? `<span class="skill-damage">⚔️ ${skill.harm}</span>` : ''}
                    ${skill.heal ? `<span class="skill-heal">💚 ${skill.heal}</span>` : ''}
                </div>
            `;
            elements.storyBattleSkills.appendChild(card);
        });
        return;
    }

    if (isUltimateAvailable) {
        elements.storySkillsHint.textContent = '⚡ ULTIMATE АТАКА ДОСТУПНА!';
    } else {
        elements.storySkillsHint.textContent = 'Выберите скилл';
    }

    AppState.availableSkills.forEach(skill => {
        const card = document.createElement('div');
        card.className = 'skill-card';
        if (isUltimateAvailable) card.classList.add('skill-card-ultimate');

        card.innerHTML = `
            <div class="skill-name">${skill.name}</div>
            <div class="skill-stats">
                ${skill.harm ? `<span class="skill-damage">⚔️ ${skill.harm}</span>` : ''}
                ${skill.heal ? `<span class="skill-heal">💚 ${skill.heal}</span>` : ''}
            </div>
        `;

        card.style.cssText = `
            padding: 10px; margin: 5px; border: 2px solid #3b4cca;
            border-radius: 6px; cursor: pointer; background: white;
            display: inline-block; transition: all 0.2s;
        `;

        card.addEventListener('click', () => {
            useStorySkill(skill, isUltimateAvailable);
        });

        elements.storyBattleSkills.appendChild(card);
    });
}

// Загрузка скиллов для игрового покемона
async function loadBattleSkillsForGamePokemon(gamePokemonDTO) {
    const pokemon = gamePokemonDTO.playerPokemon;
    console.log('loadBattleSkillsForGamePokemon:', pokemon);
    
    // Сохраняем текущего покемона
    AppState.currentBattlePokemon = pokemon;
    
    // 1) Дефолтные скиллы покемона из GAME_UPDATE
    const defaultSkills = pokemon?.defaultSkills || [];
    console.log('Default skills:', defaultSkills);
    
    // 2) Загружаем скиллы игрока через API
    try {
        const playerId = AppState.player?.id;
        if (playerId) {
            const response = await fetch(`${API_BASE_URL}/player/${playerId}/skill`);
            if (response.ok) {
                const playerSkills = await response.json();
                console.log('Player skills from API:', playerSkills);
                
                // Приобретённые скиллы со статусом NEW
                const playerNewSkills = (playerSkills || []).filter(s => s.status === 'NEW');
                console.log('Player NEW skills:', playerNewSkills);
                
                // Объединяем: defaultSkills + NEW скиллы игрока
                AppState.availableSkills = [
                    ...defaultSkills,
                    ...playerNewSkills.map(s => ({ id: s.id, ...s.skill }))
                ];
                
                console.log('Available skills:', AppState.availableSkills);
                renderBattleSkillsForSelection();
            } else {
                console.error('Failed to load player skills');
                AppState.availableSkills = defaultSkills;
                renderBattleSkillsForSelection();
            }
        } else {
            AppState.availableSkills = defaultSkills;
            renderBattleSkillsForSelection();
        }
    } catch (error) {
        console.error('Error loading player skills:', error);
        AppState.availableSkills = defaultSkills;
        renderBattleSkillsForSelection();
    }
}

// Отрисовка скиллов для выбора
function renderBattleSkillsForSelection() {
    elements.battleSkills.innerHTML = '';
    
    if (!AppState.selectedEnemyGamePokemonId) {
        elements.skillsHint.textContent = 'Сначала выберите покемона соперника';
        return;
    }
    
    // Проверяем состояние атакующего покемона
    const attackingPokemon = AppState.playerGamePokemons.find(
        p => p.playerPokemon.id === AppState.selectedPlayerGamePokemonId
    );
    
    if (!attackingPokemon) {
        elements.skillsHint.textContent = 'Покемон не найден';
        return;
    }
    
    const normalAmt = attackingPokemon.normalAmt || 0;
    const ultimateAmt = attackingPokemon.ultimateAmt || 0;
    const pokemonId = attackingPokemon.playerPokemon.id;
    const lastAttack = AppState.lastAttackTime[pokemonId];
    const lastCooldown = AppState.lastAttackCooldown[pokemonId];
    const currentTime = Date.now();
    
    // Вычисляем время до конца кулдауна
    let timeUntilCooldownEnds = 0;
    let isOnCooldown = false;
    let isUltimateAvailable = false;
    
    if (lastAttack && lastCooldown) {
        timeUntilCooldownEnds = (lastAttack + lastCooldown) - currentTime;
        isOnCooldown = timeUntilCooldownEnds > 0;
    }
    
    // Проверяем условия для ULTIMATE
    // ULTIMATE доступен только если: normalAmt > 3 И ultimateAmt < 3 И кулдаун ещё не прошёл
    if (normalAmt > 3 && ultimateAmt < 3 && isOnCooldown) {
        isUltimateAvailable = true;
    }
    
    console.log('Pokemon attack status:', {
        name: attackingPokemon.playerPokemon.name,
        normalAmt,
        ultimateAmt,
        isOnCooldown,
        timeUntilCooldownEnds: Math.round(timeUntilCooldownEnds),
        isUltimateAvailable
    });
    
    // Блокируем выбор если на кулдауне И это не ULTIMATE
    if (isOnCooldown && !isUltimateAvailable) {
        elements.skillsHint.textContent = `⏳ Кулдаун... ${(timeUntilCooldownEnds / 1000).toFixed(1)}с`;
        AppState.availableSkills.forEach(skill => {
            const card = document.createElement('div');
            card.className = 'skill-card';
            card.style.cssText = `
                padding: 10px;
                margin: 5px;
                border: 2px solid #666;
                border-radius: 6px;
                cursor: not-allowed;
                opacity: 0.5;
                display: inline-block;
                position: relative;
            `;
            card.innerHTML = `
                <div class="skill-name">${skill.name}</div>
                <div class="skill-stats">
                    ${skill.harm ? `<span class="skill-damage">⚔️ ${skill.harm}</span>` : ''}
                    ${skill.heal ? `<span class="skill-heal">💚 ${skill.heal}</span>` : ''}
                </div>
                <div class="cooldown-overlay" style="position:absolute;inset:0;background:rgba(0,0,0,0.5);border-radius:6px;display:flex;align-items:center;justify-content:center;color:#fff;font-weight:bold;">
                    ⏳ ${(timeUntilCooldownEnds / 1000).toFixed(1)}с
                </div>
            `;
            elements.battleSkills.appendChild(card);
        });
        return;
    }
    
    // Разблокируем выбор
    if (isUltimateAvailable) {
        elements.skillsHint.textContent = '⚡ ULTIMATE АТАКА ДОСТУПНА!';
    } else {
        elements.skillsHint.textContent = 'Выберите скилл';
    }
    
    AppState.availableSkills.forEach(skill => {
        const card = document.createElement('div');
        card.className = 'skill-card';
        
        // Если доступна ULTIMATE атака, добавляем яркую подсветку
        if (isUltimateAvailable) {
            card.classList.add('skill-card-ultimate');
        }
        
        card.innerHTML = `
            <div class="skill-name">${skill.name}</div>
            <div class="skill-stats">
                ${skill.harm ? `<span class="skill-damage">⚔️ ${skill.harm}</span>` : ''}
                ${skill.heal ? `<span class="skill-heal">💚 ${skill.heal}</span>` : ''}
            </div>
            ${isUltimateAvailable ? '<div class="ultimate-badge">⚡ ULTIMATE</div>' : ''}
        `;
        
        // Базовые стили
        let ultimateStyles = '';
        if (isUltimateAvailable) {
            ultimateStyles = `
                border: 3px solid #ffd700;
                box-shadow: 0 0 20px rgba(255, 215, 0, 0.8), 0 0 40px rgba(255, 215, 0, 0.4);
                animation: ultimatePulse 1s infinite;
            `;
        }
        
        card.style.cssText = `
            padding: 10px;
            margin: 5px;
            border: 2px solid #3b4cca;
            border-radius: 6px;
            cursor: pointer;
            transition: all 0.2s;
            display: inline-block;
            position: relative;
            ${ultimateStyles}
        `;
        
        card.addEventListener('mouseover', () => {
            if (isUltimateAvailable) {
                card.style.background = '#ffd700';
                card.style.color = '#000';
            } else {
                card.style.background = '#3b4cca';
                card.style.color = 'white';
            }
        });
        card.addEventListener('mouseout', () => {
            card.style.background = '';
            card.style.color = '';
        });
        
        card.addEventListener('click', () => {
            useSkillAgainstTarget(skill, isUltimateAvailable);
        });
        
        elements.battleSkills.appendChild(card);
    });
}

// Использование скилла против цели
function useSkillAgainstTarget(skill, isUltimateAvailable = false) {
    console.log('useSkillAgainstTarget:', skill, 'isUltimateAvailable:', isUltimateAvailable);

    if (!AppState.selectedPlayerGamePokemonId || !AppState.selectedEnemyGamePokemonId) {
        console.warn('Missing selection');
        return;
    }

    // Определяем режим атаки: NORMAL или ULTIMATE
    let actionMode = isUltimateAvailable ? 'ULTIMATE' : 'NORMAL';
    
    // Проверяем условия для ULTIMATE атаки ещё раз для надёжности
    if (isUltimateAvailable) {
        const attackingPokemon = AppState.playerGamePokemons.find(
            p => p.playerPokemon.id === AppState.selectedPlayerGamePokemonId
        );
        
        if (attackingPokemon) {
            const normalAmt = attackingPokemon.normalAmt || 0;
            const ultimateAmt = attackingPokemon.ultimateAmt || 0;
            const pokemonId = attackingPokemon.playerPokemon.id;
            const lastAttack = AppState.lastAttackTime[pokemonId];
            const lastCooldown = AppState.lastAttackCooldown[pokemonId];
            const currentTime = Date.now();
            
            if (!(normalAmt > 3 && ultimateAmt < 3 && lastAttack && lastCooldown && (lastAttack + lastCooldown > currentTime))) {
                // Условия не выполняются, откатываемся к NORMAL
                actionMode = 'NORMAL';
                console.log('ULTIMATE conditions no longer met, using NORMAL');
            }
        }
    }

    const moveData = {
        gameId: AppState.gameId,
        attackPlayerPokemonId: AppState.selectedPlayerGamePokemonId,
        defensePlayerPokemonId: AppState.selectedEnemyGamePokemonId,
        attackSkillId: skill.id,
        actionMode: actionMode
    };

    console.log('Sending move:', moveData);

    // Путь для отправки: /play/game/move/{gameId}
    const movePath = `${GAME_WS_CONTROLLER.APP_PREFIX}${GAME_WS_CONTROLLER.MOVE_GAME_PATH.replace('{gameId}', AppState.gameId)}`;
    console.log('Move path:', movePath);
    AppState.stompClient.send(movePath, {}, JSON.stringify(moveData));

    // Сохраняем skill cooldown для установки ПОСЛЕ подтверждения атаки
    AppState.pendingSkillCooldown = skill.cooldown;

    // Сбрасываем выбор обоих покемонов
    AppState.selectedPlayerGamePokemonId = null;
    AppState.selectedEnemyGamePokemonId = null;
    AppState.isSelectingTarget = false;
    elements.skillsHint.textContent = 'Ожидание хода...';
    elements.battleSkills.innerHTML = '';

    // Анимация будет отрисована ПОСЛЕ получения сообщения MOVE из /game/update
}

// Анимация атаки скиллом
function animateSkillAttack(attackPokemonId, defensePokemonId, skill) {
    console.log('=== animateSkillAttack START ===');
    console.log('  attackPokemonId:', attackPokemonId);
    console.log('  defensePokemonId:', defensePokemonId);
    console.log('  skill:', skill);

    // Находим карточку атакующего и защитника по имени покемона
    let attackerCard = null;
    let defenderCard = null;

    // Получаем имена атакующего и защитника из AppState
    let attackerName = null;
    let defenderName = null;

    // Ищем в playerGamePokemons
    if (AppState.playerGamePokemons) {
        const attackerPlayer = AppState.playerGamePokemons.find(p => 
            p.id === attackPokemonId || p.playerPokemon?.id === attackPokemonId
        );
        const defenderPlayer = AppState.playerGamePokemons.find(p => 
            p.id === defensePokemonId || p.playerPokemon?.id === defensePokemonId
        );
        if (attackerPlayer) attackerName = attackerPlayer.playerPokemon?.name;
        if (defenderPlayer) defenderName = defenderPlayer.playerPokemon?.name;
    }
    
    if (AppState.enemyGamePokemons) {
        const attackerEnemy = AppState.enemyGamePokemons.find(p => 
            p.id === attackPokemonId || p.playerPokemon?.id === attackPokemonId
        );
        const defenderEnemy = AppState.enemyGamePokemons.find(p => 
            p.id === defensePokemonId || p.playerPokemon?.id === defensePokemonId
        );
        if (attackerEnemy && !attackerName) attackerName = attackerEnemy.playerPokemon?.name;
        if (defenderEnemy && !defenderName) defenderName = defenderEnemy.playerPokemon?.name;
    }

    console.log('  attackerName:', attackerName);
    console.log('  defenderName:', defenderName);

    // Ищем карточки по именам
    const allCards = Array.from(document.querySelectorAll('.pokemon-battle-card'));
    console.log('  Found cards:', allCards.length);
    
    allCards.forEach(card => {
        const nameEl = card.querySelector('.pokemon-battle-name');
        if (!nameEl) return;
        const cardName = nameEl.textContent.trim();
        
        console.log(`  Card: name="${cardName}", dataset.pokemonId=${card.dataset?.pokemonId}`);
        
        if (cardName === attackerName && !attackerCard) {
            attackerCard = card;
            console.log('  -> Found attacker card');
        }
        if (cardName === defenderName && !defenderCard) {
            defenderCard = card;
            console.log('  -> Found defender card');
        }
    });

    if (!attackerCard || !defenderCard) {
        console.error('=== animateSkillAttack FAILED ===');
        console.error('  attackerCard:', attackerCard);
        console.error('  defenderCard:', defenderCard);
        console.error('  attackerName:', attackerName);
        console.error('  defenderName:', defenderName);
        return;
    }

    console.log('=== animateSkillAttack FOUND ===');

    // Создаём элемент анимации с изображением скилла
    const animationEl = document.createElement('div');
    const skillImageUrl = skill.imageName
        ? `https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/items/${skill.imageName}.png`
        : 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAxMDAgMTAwIj48Y2lyY2xlIGN4PSI1MCIgY3k9IjUwIiByPSI0NSIgZmlsbD0iI2ZmZDcwMCIvPjwvc3ZnPg==';

    // Получаем координаты ДО добавления элемента
    const attackerRect = attackerCard.getBoundingClientRect();
    const defenderRect = defenderCard.getBoundingClientRect();

    // Старт: центр карточки атакующего
    const startX = attackerRect.left + attackerRect.width / 2 - 25;
    const startY = attackerRect.top + attackerRect.height / 2 - 25;
    
    // Финиш: центр карточки защитника
    const endX = defenderRect.left + defenderRect.width / 2 - 25;
    const endY = defenderRect.top + defenderRect.height / 2 - 25;

    console.log('  attackerRect:', attackerRect);
    console.log('  defenderRect:', defenderRect);
    console.log('  startPos:', startX, startY);
    console.log('  endPos:', endX, endY);

    // Устанавливаем начальные стили
    animationEl.style.cssText = `
        position: fixed;
        width: 50px;
        height: 50px;
        background-image: url('${skillImageUrl}');
        background-size: contain;
        background-repeat: no-repeat;
        background-position: center;
        pointer-events: none;
        z-index: 10000;
        filter: drop-shadow(0 0 10px rgba(255, 215, 0, 0.8));
        left: ${startX}px;
        top: ${startY}px;
        opacity: 1;
        transform: scale(1);
    `;

    document.body.appendChild(animationEl);

    // Force reflow перед запуском анимации
    void animationEl.offsetWidth;

    // Анимация полёта
    const duration = 600; // 600мс
    const startTime = Date.now();

    function animate() {
        const elapsed = Date.now() - startTime;
        const progress = Math.min(elapsed / duration, 1);

        // Линейная интерполяция
        const currentX = startX + (endX - startX) * progress;
        const currentY = startY + (endY - startY) * progress;

        animationEl.style.left = `${currentX}px`;
        animationEl.style.top = `${currentY}px`;
        animationEl.style.transform = `scale(${1 + progress * 0.3})`;

        if (progress < 1) {
            requestAnimationFrame(animate);
        } else {
            // Анимация завершена
            animationEl.remove();
            console.log('=== Animation complete ===');
            // Показываем кулдаун на АТАКУЮЩЕМ (не на защитнике!)
            showCooldownOnPokemon(attackerCard, skill.cooldown);
        }
    }

    // Запускаем анимацию
    requestAnimationFrame(animate);
}

// Показ кулдауна на покемоне (на атакующем, а не на защитнике!)
function showCooldownOnPokemon(pokemonCard, cooldownMs) {
    const cooldownEl = document.createElement('div');
    cooldownEl.className = 'cooldown-indicator';
    cooldownEl.style.cssText = `
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        background: rgba(255, 193, 7, 0.3);
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 24px;
        color: white;
        pointer-events: none;
        z-index: 100;
    `;
    cooldownEl.innerHTML = '⏳';
    pokemonCard.style.position = 'relative';
    pokemonCard.appendChild(cooldownEl);
    
    // Таймер обратного отсчёта
    const startTime = Date.now();
    const interval = setInterval(() => {
        const elapsed = Date.now() - startTime;
        const remaining = cooldownMs - elapsed;
        
        if (remaining <= 0) {
            clearInterval(interval);
            cooldownEl.remove();
        } else {
            cooldownEl.textContent = `⏳ ${Math.ceil(remaining / 1000)}`;
        }
    }, 500);
}

// Обновление статуса игры
function updateGameStatus(game) {
    const statusText = game.status === 'NEW' ? 'Ожидание боя' :
                       game.status === 'IN_PROGRESS' ? 'Бой идет' :
                       game.status === 'FINISHED' ? 'Игра завершена' : game.status;
    elements.gameStatusText.textContent = statusText;
}

// Обновление покемонов в игре
async function updateGamePokemons(gamePokemons) {
    console.log('=== updateGamePokemons ===');
    console.log('gamePokemons:', gamePokemons);
    console.log('playerPokemonId:', AppState.playerPokemonId);

    // Загружаем покемонов игрока через API, чтобы определить, какой принадлежит игроку
    let playerPokemonIds = [];
    if (AppState.player?.id) {
        try {
            const response = await fetch(`${API_BASE_URL}/player/${AppState.player.id}/pokemon`);
            if (response.ok) {
                const playerPokemons = await response.json();
                playerPokemonIds = playerPokemons.map(p => p.id);
                console.log('Player pokemon IDs from API:', playerPokemonIds);
            }
        } catch (error) {
            console.error('Error loading player pokemons:', error);
        }
    }

    gamePokemons.forEach((gamePokemon, index) => {
        const pokemon = gamePokemon.playerPokemon;
        // Определяем, принадлежит ли покемон игроку, по ID из API
        // Если playerPokemonIds пуст (API ещё не загрузился), используем первый покемон для PVE
        let isPlayer = pokemon && playerPokemonIds.includes(pokemon.id);
        if (playerPokemonIds.length === 0 && index === 0) {
            isPlayer = true;
            console.log('PVE mode: using first pokemon as player');
        }

        console.log(`Checking pokemon #${index}: ${pokemon?.name}, id=${pokemon?.id}, isPlayer=${isPlayer}`);
        console.log(`  imageName: ${pokemon?.imageName}, hp: ${gamePokemon?.hp}`);

        // Сохраняем начальное HP покемона (при первом получении)
        if (pokemon?.id && !AppState.pokemonMaxHp[pokemon.id]) {
            AppState.pokemonMaxHp[pokemon.id] = gamePokemon.hp || 1000;
            console.log(`  Saved initial HP for ${pokemon.name}: ${AppState.pokemonMaxHp[pokemon.id]}`);
        }

        const maxHp = AppState.pokemonMaxHp[pokemon?.id] || 1000;

        if (isPlayer) {
            // Обновляем данные игрока - сохраняем ID игрового покемона (gamePokemon.id, НЕ playerPokemon.id!)
            AppState.playerGamePokemonId = gamePokemon.id;
            console.log('>>> SET playerGamePokemonId =', AppState.playerGamePokemonId, '(GamePokemon ID)');

            // Сохраняем ID покемона игрока
            if (pokemon?.id) {
                AppState.playerPokemonId = pokemon.id;
                console.log('>>> SET playerPokemonId =', AppState.playerPokemonId, '(PlayerPokemon ID)');
            }
            elements.playerPokemonName.textContent = pokemon.name || 'Ваш покемон';
            elements.playerHpText.textContent = `${gamePokemon.hp || 0}/${maxHp}`;
            updateHpBar(elements.playerHpBar, gamePokemon.hp, maxHp);

            // Используем imageName из ответа game_update для отображения иконки
            const imageUrl = getPokemonImageFromName(pokemon.imageName || pokemon.name);
            console.log('Player pokemon imageUrl:', imageUrl, 'from imageName:', pokemon.imageName);
            if (imageUrl) {
                elements.playerPokemonImg.src = imageUrl;
                elements.playerPokemonImg.onerror = () => {
                    console.error('Player pokemon image failed to load:', imageUrl);
                };
            }

            // Загружаем скиллы для битвы
            loadBattleSkills(pokemon);
        } else {
            // Обновляем данные соперника - сохраняем ID игрового покемона (gamePokemon.id, НЕ playerPokemon.id!)
            AppState.enemyGamePokemonId = gamePokemon.id;
            console.log('>>> SET enemyGamePokemonId =', AppState.enemyGamePokemonId, '(GamePokemon ID)');

            elements.enemyPokemonName.textContent = pokemon.name || 'Соперник';
            elements.enemyHpText.textContent = `${gamePokemon.hp || 0}/${maxHp}`;
            updateHpBar(elements.enemyHpBar, gamePokemon.hp, maxHp);

            // Используем imageName из ответа game_update для отображения иконки
            const imageUrl = getPokemonImageFromName(pokemon.imageName || pokemon.name);
            console.log('Enemy pokemon imageUrl:', imageUrl, 'from imageName:', pokemon.imageName);
            if (imageUrl) {
                elements.enemyPokemonImg.src = imageUrl;
                elements.enemyPokemonImg.onerror = () => {
                    console.error('Enemy pokemon image failed to load:', imageUrl);
                };
            }
        }
    });
}

// Обновление полоски HP
function updateHpBar(barElement, currentHp, maxHp) {
    const percentage = (currentHp / maxHp) * 100;
    barElement.style.width = `${percentage}%`;
    
    // Обновляем цвет в зависимости от HP
    barElement.classList.remove('low', 'medium');
    if (percentage <= 25) {
        barElement.classList.add('low');
    } else if (percentage <= 50) {
        barElement.classList.add('medium');
    }
}

// Загрузка скиллов для битвы
async function loadBattleSkills(pokemon) {
    console.log('loadBattleSkills: called with pokemon:', pokemon);
    
    // Сохраняем текущего покемона для обновления скиллов
    AppState.currentBattlePokemon = pokemon;

    // Берём дефолтные скиллы из API покемона (поле defaultSkills)
    const defaultSkills = pokemon?.defaultSkills || [];
    console.log('loadBattleSkills: defaultSkills:', defaultSkills);

    // Загружаем актуальные скиллы игрока через API
    await refreshPlayerSkills();

    // Приобретённые скиллы игрока (отдельно купленные)
    const playerSkills = AppState.skills || [];
    console.log('loadBattleSkills: playerSkills:', playerSkills);

    // Объединяем скиллы покемона и игрока
    AppState.playerSkills = [
        ...defaultSkills,
        ...playerSkills
    ];
    console.log('loadBattleSkills: combined playerSkills:', AppState.playerSkills);

    renderBattleSkills();
}

// Отображение скиллов для битвы
function renderBattleSkills() {
    elements.battleSkills.innerHTML = '';

    // Разделяем дефолтные и приобретённые скиллы
    const defaultSkillIds = new Set();
    const defaultSkills = [];
    const purchasedSkills = [];

    AppState.playerSkills.forEach(skill => {
        // Определяем структуру скилла
        let skillId, skillObj;

        if (skill.skill) {
            // Приобретённый скилл игрока: { id, skill: { id, name, harm, heal } }
            skillId = skill.skill.id;
            skillObj = skill.skill;
            purchasedSkills.push({ id: skill.id, ...skillObj });
        } else if (skill.id && skill.name !== undefined) {
            // Дефолтный скилл из API: { id, name, harm, heal }
            skillId = skill.id;
            skillObj = skill;
            defaultSkills.push({ id: skillId, ...skillObj });
            defaultSkillIds.add(skillId);
        }
    });

    // Группируем приобретённые скиллы по имени
    const skillGroups = {};
    purchasedSkills.forEach(skill => {
        const key = skill.name;
        if (!skillGroups[key]) {
            skillGroups[key] = {
                id: skill.id,
                name: skill.name,
                harm: skill.harm || 0,
                heal: skill.heal || 0,
                count: 1
            };
        } else {
            skillGroups[key].count++;
        }
    });

    // Создаём массив для отображения: дефолтные скиллы + сгруппированные приобретённые
    const skillsToRender = [
        ...defaultSkills,
        ...Object.values(skillGroups)
    ];

    // Убираем дубликаты: если приобретённый скилл совпадает с дефолтным, показываем только дефолтный
    const renderedSkillNames = new Set(defaultSkills.map(s => s.name));
    const uniqueSkills = skillsToRender.filter(skill => {
        if (defaultSkillIds.has(skill.id)) {
            return true;
        }
        if (renderedSkillNames.has(skill.name)) {
            return false;
        }
        renderedSkillNames.add(skill.name);
        return true;
    });

    uniqueSkills.forEach(skill => {
        const btn = document.createElement('button');
        btn.className = 'battle-skill-btn';

        const skillName = skill.name || 'Unknown';
        const harm = skill.harm || 0;
        const heal = skill.heal || 0;
        const count = skill.count || 0;
        const isDefault = defaultSkills.some(s => s.name === skillName);

        console.log('Rendering skill:', { skillName, harm, heal, count, isDefault });

        // Формируем HTML с количеством для приобретённых скиллов
        let skillHtml = `
            <span class="battle-skill-name">${skillName}</span>
            <span class="battle-skill-stats">💥 ${harm} | 💚 ${heal}</span>
        `;

        // Добавляем количество только для приобретённых скиллов (не дефолтных)
        if (!isDefault && count > 0) {
            skillHtml += `
                <span class="battle-skill-count">x${count}</span>
            `;
        }

        btn.innerHTML = skillHtml;

        // Для дефолтных скиллов используем их ID, для приобретённых - первый ID из группы
        const useSkillId = isDefault 
            ? defaultSkills.find(s => s.name === skillName)?.id 
            : skill.id;

        btn.addEventListener('click', () => useSkill(useSkillId, skillName));

        elements.battleSkills.appendChild(btn);
    });
}

// Использование скилла через WebSocket
async function useSkill(skillId, skillName) {
    console.log('=== useSkill called ===');
    console.log('AppState.playerGamePokemonId:', AppState.playerGamePokemonId);
    console.log('AppState.enemyGamePokemonId:', AppState.enemyGamePokemonId);
    console.log('AppState.playerPokemonId:', AppState.playerPokemonId);
    console.log('AppState.isPlayerTurn:', AppState.isPlayerTurn);
    console.log('AppState.activeAnimations:', AppState.activeAnimations);

    if (!AppState.gameId || !AppState.playerGamePokemonId || !AppState.enemyGamePokemonId || !AppState.stompClient) {
        console.error('Game not ready');
        return;
    }

    // Проверка: ход игрока и нет активных анимаций?
    if (!AppState.isPlayerTurn || AppState.activeAnimations > 0) {
        console.log('Cannot use skill: not player turn or animations active');
        return;
    }

    // Блокируем кнопки скиллов на время анимации (3 сек)
    disableSkillButtons();
    AppState.isPlayerTurn = false;

    const gameAction = {
        gameId: AppState.gameId,
        attackGamePokemonId: AppState.playerGamePokemonId,
        attackSkillId: skillId,
        defenseGamePokemonId: AppState.enemyGamePokemonId
    };

    console.log('Sending gameAction:', JSON.stringify(gameAction));

    // Отправляем ход через WebSocket (с gameId в пути)
    const moveDestination = `${GAME_WS_CONTROLLER.APP_PREFIX}${GAME_WS_CONTROLLER.MOVE_GAME_PATH.replace('{gameId}', AppState.gameId)}`;
    console.log('Sending move to:', moveDestination, gameAction);
    AppState.stompClient.send(moveDestination, {}, JSON.stringify(gameAction));

    // Анимация и разблокировка кнопок будут в handleMoveAction после получения ответа
}

// Использование скилла в story-игре
async function useStorySkill(skill, isUltimateAvailable = false) {
    console.log('=== useStorySkill called ===');
    console.log('  skill:', skill);
    console.log('  isUltimateAvailable:', isUltimateAvailable);
    console.log('  storyLevelProgressId:', AppState.storyLevelProgressId);
    console.log('  selectedPlayerGamePokemonId:', AppState.selectedPlayerGamePokemonId);
    console.log('  selectedEnemyGamePokemonId:', AppState.selectedEnemyGamePokemonId);

    if (!AppState.storyLevelProgressId || !AppState.selectedPlayerGamePokemonId || !AppState.selectedEnemyGamePokemonId || !AppState.stompClient) {
        console.error('Story game not ready');
        return;
    }

    // Проверка: ход игрока и нет активных анимаций?
    if (!AppState.isPlayerTurn || AppState.activeAnimations > 0) {
        console.log('Cannot use skill: not player turn or animations active');
        return;
    }

    // Определяем режим атаки: NORMAL или ULTIMATE
    let actionMode = isUltimateAvailable ? 'ULTIMATE' : 'NORMAL';

    // Проверяем условия для ULTIMATE атаки ещё раз для надёжности
    if (isUltimateAvailable) {
        const attackingPokemon = AppState.playerGamePokemons.find(
            p => p.playerPokemon.id === AppState.selectedPlayerGamePokemonId
        );

        if (attackingPokemon) {
            const normalAmt = attackingPokemon.normalAmt || 0;
            const ultimateAmt = attackingPokemon.ultimateAmt || 0;
            const pokemonId = attackingPokemon.playerPokemon.id;
            const lastAttack = AppState.lastAttackTime[pokemonId];
            const lastCooldown = AppState.lastAttackCooldown[pokemonId];
            const currentTime = Date.now();

            if (!(normalAmt > 3 && ultimateAmt < 3 && lastAttack && lastCooldown && (lastAttack + lastCooldown > currentTime))) {
                // Условия не выполняются, откатываемся к NORMAL
                actionMode = 'NORMAL';
                console.log('ULTIMATE conditions no longer met, using NORMAL');
            }
        }
    }

    // Блокируем кнопки скиллов на время анимации
    disableStorySkillButtons();
    AppState.isPlayerTurn = false;

    const storyAction = {
        storyLevelProgressId: AppState.storyLevelProgressId,
        attackPlayerPokemonId: AppState.selectedPlayerGamePokemonId,
        attackSkillId: skill.id,
        defensePlayerPokemonId: AppState.selectedEnemyGamePokemonId,
        actionMode: actionMode
    };

    console.log('Sending storyAction:', JSON.stringify(storyAction));

    // Отправляем ход через WebSocket на /play/story/level/move/{id}
    const moveDestination = `/play/story/level/move/${AppState.storyLevelProgressId}`;
    console.log('Sending story move to:', moveDestination);
    AppState.stompClient.send(moveDestination, {}, JSON.stringify(storyAction));

    // Сохраняем skill для установки кулдауна после получения подтверждения
    AppState.pendingSkillCooldown = skill.cooldown;

    // Сбрасываем выбор обоих покемонов
    AppState.selectedPlayerGamePokemonId = null;
    AppState.selectedEnemyGamePokemonId = null;
    AppState.isSelectingTarget = false;
    elements.storySkillsHint.textContent = 'Ожидание хода...';
    elements.storyBattleSkills.innerHTML = '';

    // Анимация и разблокировка кнопок будут в handleStoryMoveAction после получения ответа
}

// Блокировка кнопок скиллов для story-игры
function disableStorySkillButtons() {
    const buttons = elements.storyBattleSkills.querySelectorAll('.battle-skill-btn');
    buttons.forEach(btn => btn.disabled = true);
}

// Разблокировка кнопок скиллов для story-игры
function enableStorySkillButtons() {
    const buttons = elements.storyBattleSkills.querySelectorAll('.battle-skill-btn');
    buttons.forEach(btn => btn.disabled = false);
    AppState.isPlayerTurn = true;
}

// Блокировка кнопок скиллов
function disableSkillButtons() {
    const buttons = elements.battleSkills.querySelectorAll('.battle-skill-btn');
    buttons.forEach(btn => btn.disabled = true);
}

// Разблокировка кнопок скиллов
function enableSkillButtons() {
    const buttons = elements.battleSkills.querySelectorAll('.battle-skill-btn');
    buttons.forEach(btn => btn.disabled = false);
}

// Обновление списка приобретённых скиллов
async function refreshPlayerSkills() {
    try {
        // Используем AppState.player если есть, иначе берём из localStorage
        const player = AppState.player || JSON.parse(localStorage.getItem('pokemonFightPlayer'));
        if (!player?.id) {
            console.warn('refreshPlayerSkills: player ID not found');
            return;
        }

        const response = await fetch(`${API_BASE_URL}/player/${player.id}/skill`);
        if (!response.ok) {
            console.warn('refreshPlayerSkills: response not ok, status:', response.status);
            return;
        }

        const skills = await response.json();
        console.log('refreshPlayerSkills: loaded', skills.length, 'skills:', skills);

        // Сохраняем только приобретённые скиллы (не дефолтные)
        AppState.skills = skills;
    } catch (error) {
        console.error('Error refreshing skills:', error);
    }
}

// Добавление записи в журнал боя
function addBattleLog(message, type = 'system') {
    const entry = document.createElement('div');
    entry.className = `battle-log-entry ${type}`;
    entry.textContent = message;
    elements.battleLog.appendChild(entry);
    elements.battleLog.scrollTop = elements.battleLog.scrollHeight;
}

// Обработка завершения игры
function handleGameFinished(game) {
    console.log('=== Game Finished ===', game);
    console.log('Winner Player DTO:', game.winnerPlayerDTO);
    console.log('Winner ID:', game.winnerPlayerDTO?.id);
    console.log('AppState.player:', AppState.player);
    console.log('AppState.player.id:', AppState.player?.id);
    
    // Сравниваем ID победителя с ID текущего игрока
    const winnerId = game.winnerPlayerDTO?.id;
    const playerId = AppState.player?.id;
    
    console.log('Comparing:', winnerId, '===', playerId);
    console.log('Types:', typeof winnerId, typeof playerId);
    
    const isVictory = winnerId && playerId && String(winnerId) === String(playerId);
    console.log('Is Victory:', isVictory);

    if (isVictory) {
        console.log('🏆 Showing VICTORY modal');
        elements.victoryModal.classList.remove('hidden');
    } else {
        console.log('💀 Showing DEFEAT modal');
        elements.defeatModal.classList.remove('hidden');
    }
}

// Закрытие модального окна результата
function closeResultModal() {
    elements.victoryModal.classList.add('hidden');
    elements.defeatModal.classList.add('hidden');

    // Для story-уровней - не выходим, а просто закрываем модалку
    // (соединение уже разорвано в handleStoryLevelFinished)
    if (AppState.lastStoryLevelStatus) {
        console.log('Closing result modal for story level, status:', AppState.lastStoryLevelStatus);
        // Не вызываем exitStoryGame, так как соединение уже закрыто
        return;
    }

    // Выход из текущей игры (обычной или story)
    if (!elements.storyGamePage.classList.contains('hidden')) {
        exitStoryGame();
    } else {
        exitGame();
    }
}

// Выход из игры
function exitGame() {
    // Отключаем WebSocket
    disconnectFromGame();

    // Удаляем обработчик кнопки "Назад"
    window.removeEventListener('popstate', handleBrowserBack);

    // Сбрасываем состояние игры
    AppState.gameId = null;
    AppState.gameData = null;
    AppState.playerPokemonId = null;
    AppState.playerGamePokemonId = null;
    AppState.enemyGamePokemonId = null;
    AppState.selectedPlayerGamePokemonId = null;
    AppState.selectedEnemyGamePokemonId = null;
    AppState.playerGamePokemons = [];
    AppState.enemyGamePokemons = [];
    AppState.pokemonMaxHp = {};  // Сбрасываем начальное HP
    AppState.lastAttackTime = {};
    AppState.lastAttackCooldown = {};
    AppState.pendingSkillCooldown = null;

    // Сбрасываем состояние истории
    AppState.storyProgressId = null;
    AppState.storyLevelProgressId = null;  // ← Важно!
    AppState.storyLevelData = null;
    AppState.storyCharacters = [];
    AppState.currentCharacterIndex = 0;

    // Очищаем DOM от элементов игры
    elements.battleLog.innerHTML = '';
    document.querySelectorAll('.pokemon-card').forEach(el => el.remove());
    document.querySelectorAll('.skill-projectile').forEach(el => el.remove());
    document.querySelectorAll('.cooldown-indicator').forEach(el => el.remove());
    document.querySelectorAll('#story-scene').forEach(el => el.remove());

    // Показываем личный кабинет
    elements.gamePage.classList.add('hidden');
    elements.dashboardPage.classList.remove('hidden');

    // Обновляем данные игрока
    updatePlayerData();
}

// Выход из story-игры
function exitStoryGame() {
    // Отключаем WebSocket
    disconnectFromGame();

    // Удаляем обработчик кнопки "Назад"
    window.removeEventListener('popstate', handleBrowserBack);

    // Сбрасываем состояние story-игры
    AppState.storyProgressId = null;
    AppState.storyLevelProgressId = null;
    AppState.storyLevelData = null;
    AppState.storyCharacters = [];
    AppState.currentCharacterIndex = 0;
    AppState.playerGamePokemons = [];
    AppState.enemyGamePokemons = [];
    AppState.pokemonMaxHp = {};
    AppState.lastAttackTime = {};
    AppState.lastAttackCooldown = {};
    AppState.pendingSkillCooldown = null;

    // Очищаем DOM
    elements.storyBattleLog.innerHTML = '';
    document.querySelectorAll('.pokemon-card').forEach(el => el.remove());
    document.querySelectorAll('.skill-projectile').forEach(el => el.remove());
    document.querySelectorAll('.cooldown-indicator').forEach(el => el.remove());
    document.querySelectorAll('#story-scene').forEach(el => el.remove());

    // Показываем личный кабинет
    elements.storyGamePage.classList.add('hidden');
    elements.dashboardPage.classList.remove('hidden');

    // Обновляем данные игрока
    updatePlayerData();
}

// Показать страницу игры
function showGamePage() {
    elements.dashboardPage.classList.add('hidden');
    elements.dashboardPage.classList.remove('active');
    elements.gamePage.classList.remove('hidden');
    elements.gamePage.classList.add('active');

    // Очищаем журнал боя
    elements.battleLog.innerHTML = '';
    addBattleLog('Битва началась!', 'system');
}

// Показать страницу story-игры
function showStoryGamePage() {
    elements.dashboardPage.classList.add('hidden');
    elements.dashboardPage.classList.remove('active');
    elements.gamePage.classList.add('hidden');
    elements.storyGamePage.classList.remove('hidden');
    elements.storyGamePage.classList.add('active');

    // Устанавливаем фон локации
    const locationFilename = AppState.storyLevelData?.storyLevelLocation;
    if (locationFilename) {
        const locationPath = `/game.plots/locations/${locationFilename}`;
        console.log('Setting story background to:', locationPath);
        elements.storyBattleBg.style.backgroundImage = `url('${locationPath}')`;
    }

    // Очищаем журнал боя
    elements.storyBattleLog.innerHTML = '';
    addStoryBattleLog('История началась!', 'system');
}

// Добавить запись в журнал story-битвы
function addStoryBattleLog(message, type = 'system') {
    const entry = document.createElement('div');
    entry.className = `battle-log-entry ${type}`;
    entry.textContent = message;
    elements.storyBattleLog.appendChild(entry);
    elements.storyBattleLog.scrollTop = elements.storyBattleLog.scrollHeight;
}

// Показать страницу авторизации
function showAuthPage() {
    elements.dashboardPage.classList.add('hidden');
    elements.authPage.classList.remove('hidden');
}

// Установка состояния загрузки кнопки
function setLoading(btn, isLoading) {
    const btnText = btn.querySelector('.btn-text');
    const loader = btn.querySelector('.loader');
    
    if (isLoading) {
        btnText.classList.add('hidden');
        loader.classList.remove('hidden');
        btn.disabled = true;
    } else {
        btnText.classList.remove('hidden');
        loader.classList.add('hidden');
        btn.disabled = false;
    }
}

// Показать ошибку
function showError(errorElement, message) {
    errorElement.textContent = message;
    errorElement.classList.remove('hidden');
}

// Скрыть ошибку
function hideError(errorElement) {
    errorElement.textContent = '';
    errorElement.classList.add('hidden');
}

// Сохранение данных игрока в localStorage
function savePlayerToStorage(player) {
    AppState.player = player;
    localStorage.setItem('pokemonFightPlayer', JSON.stringify(player));
}

// Загрузка данных игрока из localStorage
function loadPlayerFromStorage() {
    const stored = localStorage.getItem('pokemonFightPlayer');
    if (stored) {
        try {
            const data = JSON.parse(stored);
            AppState.player = data;
        } catch (e) {
            console.error('Error loading player from storage:', e);
            clearPlayerStorage();
        }
    }
}

// Очистка данных игрока
function clearPlayerStorage() {
    AppState.player = null;
    AppState.pokemons = [];
    AppState.skills = [];
    AppState.shopPokemons = [];
    AppState.shopSkills = [];
    localStorage.removeItem('pokemonFightPlayer');
}

// Обработка выхода
function handleLogout() {
    clearPlayerStorage();
    showAuthPage();
    
    elements.loginNickname.value = '';
    elements.registerNickname.value = '';
    hideError(elements.loginError);
    hideError(elements.registerError);
    
    // Сброс навигации
    switchPage('dashboard');
    switchShopTab('pokemon');
}

// Экспорт функций для использования в других модулях
window.PokemonFight = {
    getState: () => AppState,
    getPlayer: () => AppState.player
};
