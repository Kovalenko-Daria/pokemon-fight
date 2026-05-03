// Конфигурация API
const API_BASE_URL = 'http://localhost:8080/api/v1';

// Состояние приложения
const AppState = {
    player: null,           // Полный объект игрока
    pokemons: [],           // Покемоны игрока
    skills: [],             // Скиллы игрока
    shopPokemons: [],       // Покемоны в магазине
    shopSkills: []          // Скиллы в магазине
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
    
    // Текущие игры
    currentGamesContainer: document.getElementById('current-games')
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
    
    // Загружаем текущие игры
    loadCurrentGames();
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
    elements.shopPage.classList.remove('active');
    elements.topPage.classList.remove('active');
    
    if (page === 'dashboard') {
        elements.dashboardContent.classList.add('active');
    } else if (page === 'shop') {
        elements.shopPage.classList.add('active');
        // Загружаем данные магазина, только если они ещё не загружены
        if (AppState.shopPokemons.length === 0 && AppState.shopSkills.length === 0) {
            loadShopData();
        } else {
            renderShopData();
        }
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
    
    // Перерисовываем данные при переключении вкладки, только если они уже загружены
    if (AppState.shopPokemons.length > 0 || AppState.shopSkills.length > 0) {
        renderShopData();
    }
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
    try {
        const [pokemonRes, skillRes] = await Promise.all([
            fetch(`${API_BASE_URL}/shop/buy/pokemon`),
            fetch(`${API_BASE_URL}/shop/buy/skill`)
        ]);
        
        if (pokemonRes.ok) {
            AppState.shopPokemons = await pokemonRes.json();
        }
        
        if (skillRes.ok) {
            AppState.shopSkills = await skillRes.json();
        }
        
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
        
        const statusText = game.status === 'WAITING' ? 'Ожидание' : 
                          game.status === 'IN_PROGRESS' ? 'В процессе' : 
                          game.status === 'FINISHED' ? 'Завершена' : game.status;
        
        const typeText = game.type === 'PVE' ? 'Игрок vs Компьютер' : 
                        game.type === 'PVP' ? 'Игрок vs Игрок' : game.type;
        
        const winnerText = game.winnerPlayerDTO ? 
            `🏆 Победитель: ${game.winnerPlayerDTO.nickname}` : '';
        
        card.innerHTML = `
            <div class="game-status game-status-${game.status}">${statusText}</div>
            <div class="game-type">${typeText}</div>
            ${winnerText ? `<div class="game-winner">${winnerText}</div>` : ''}
            <div class="game-id">ID: ${game.id}</div>
        `;
        
        elements.currentGamesContainer.appendChild(card);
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
    if (!imageName) return null;
    // Преобразуем имя в формат для PokeAPI: нижний регистр, пробелы заменяем на дефисы
    const cleanName = imageName.toLowerCase().replace(/\s+/g, '-');
    return `https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/${cleanName}.png`;
}

// Получение URL изображения для скилла
function getSkillImage(item) {
    // Берём imageName из ответа API
    const skill = item.skill || item;
    const imageName = skill.imageName || skill.name;
    if (!imageName) return null;
    // Преобразуем имя в формат для PokeAPI: нижний регистр, пробелы заменяем на дефисы
    const cleanName = imageName.toLowerCase().replace(/\s+/g, '-');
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
        'NORMAL': '⭐ Обычный'
    };
    return typeNames[type] || type || 'Покемон';
}

// Покупка предмета
window.buyItem = async function(type, id) {
    if (!AppState.player || !AppState.player.id) {
        alert('Ошибка: игрок не авторизован');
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
            const result = await response.json();
            
            // Обновляем список приобретённых предметов
            if (type === 'pokemon') {
                // Добавляем нового покемона в список
                AppState.pokemons.push(result);
                renderCards(elements.shopPokemonOwned, AppState.pokemons, 'pokemon', 'owned');
                renderCards(elements.shopPokemonBuy, AppState.shopPokemons, 'pokemon', 'buy');
            } else {
                // Добавляем новый скилл в список
                AppState.skills.push(result);
                // Группируем и отображаем скиллы
                renderGroupedSkills(elements.shopSkillOwned, AppState.skills, 'owned');
                renderCards(elements.shopSkillBuy, AppState.shopSkills, 'skill', 'buy');
            }
            
            // Обновляем данные игрока (баланс)
            await updatePlayerData();
        } else {
            const errorData = await response.json().catch(() => ({}));
            alert(`Ошибка покупки: ${errorData.message || 'Неизвестная ошибка'}`);
        }
    } catch (error) {
        console.error('Buy error:', error);
        alert('Ошибка подключения к серверу');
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
            // Находим и удаляем возвращённый скилл из списка
            const skillIndex = AppState.skills.findIndex(s => s.id === currentReturnSkillId);
            if (skillIndex !== -1) {
                AppState.skills.splice(skillIndex, 1);
            }
            
            // Перерисовываем скиллы
            renderGroupedSkills(elements.shopSkillOwned, AppState.skills, 'owned');
            
            closeReturnModal();
            
            // Обновляем данные игрока
            await updatePlayerData();
        } else {
            const errorData = await response.json().catch(() => ({}));
            alert(`Ошибка возврата: ${errorData.message || 'Неизвестная ошибка'}`);
        }
    } catch (error) {
        console.error('Return skill error:', error);
        alert('Ошибка подключения к серверу');
    }
}

// Сохранение имени покемона
async function savePokemonName() {
    if (!currentEditingPokemon) return;
    
    const newName = elements.modalPokemonName.value.trim();
    if (!newName) {
        alert('Введите имя покемона');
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
            const updatedPokemons = await response.json();
            
            // Обновляем список покемонов
            AppState.pokemons = updatedPokemons;
            
            // Перерисовываем карточки
            renderCards(elements.shopPokemonOwned, AppState.pokemons, 'pokemon', 'owned');
            
            closeModal();
        } else {
            const errorData = await response.json().catch(() => ({}));
            alert(`Ошибка сохранения: ${errorData.message || 'Неизвестная ошибка'}`);
        }
    } catch (error) {
        console.error('Save pokemon name error:', error);
        alert('Ошибка подключения к серверу');
    }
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
