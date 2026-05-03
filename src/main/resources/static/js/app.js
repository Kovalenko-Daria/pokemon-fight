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
    
    // Магазин
    shopTabBtns: document.querySelectorAll('.shop-tab-btn'),
    shopPokemonTab: document.getElementById('shop-pokemon'),
    shopSkillTab: document.getElementById('shop-skill'),
    shopPokemonOwned: document.getElementById('shop-pokemon-owned'),
    shopPokemonBuy: document.getElementById('shop-pokemon-buy'),
    shopSkillOwned: document.getElementById('shop-skill-owned'),
    shopSkillBuy: document.getElementById('shop-skill-buy')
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
    
    // Рендер скиллов
    renderCards(elements.shopSkillOwned, ownedSkills, 'skill', 'owned');
    renderCards(elements.shopSkillBuy, buySkills, 'skill', 'buy');
}

// Рендер карточек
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

// Покупка предмета (заглушка для будущей реализации)
window.buyItem = function(type, id) {
    console.log(`Buying ${type} with id ${id}`);
    // Здесь будет логика покупки
    alert(`Покупка ${type} с ID ${id} будет реализована в следующем шаге`);
};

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
