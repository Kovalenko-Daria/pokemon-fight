// Конфигурация API
const API_BASE_URL = 'http://localhost:8080/api/v1';

// Состояние приложения
const AppState = {
    playerId: null,
    playerNickname: null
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
    gameContainer: document.getElementById('game-container')
};

// Инициализация при загрузке
document.addEventListener('DOMContentLoaded', () => {
    loadPlayerFromStorage();
    initEventListeners();
    
    if (AppState.playerId && AppState.playerNickname) {
        showDashboard();
    } else {
        showAuthPage();
    }
});

// Инициализация обработчиков событий
function initEventListeners() {
    // Переключение вкладок
    elements.tabBtns.forEach(btn => {
        btn.addEventListener('click', () => switchTab(btn.dataset.tab));
    });
    
    // Кнопка входа
    elements.loginBtn.addEventListener('click', handleLogin);
    
    // Кнопка регистрации
    elements.registerBtn.addEventListener('click', handleRegister);
    
    // Кнопка выхода
    elements.logoutBtn.addEventListener('click', handleLogout);
    
    // Обработка Enter в полях ввода
    elements.loginNickname.addEventListener('keypress', (e) => {
        if (e.key === 'Enter') handleLogin();
    });
    
    elements.registerNickname.addEventListener('keypress', (e) => {
        if (e.key === 'Enter') handleRegister();
    });
}

// Переключение вкладок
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
    
    // Очистка ошибок
    hideError(elements.loginError);
    hideError(elements.registerError);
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
            savePlayerToStorage(data.id, data.nickname);
            showDashboard();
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
            savePlayerToStorage(data.id, data.nickname);
            showDashboard();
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

// Обработка выхода
function handleLogout() {
    clearPlayerStorage();
    showAuthPage();
    
    // Очистка полей
    elements.loginNickname.value = '';
    elements.registerNickname.value = '';
    hideError(elements.loginError);
    hideError(elements.registerError);
}

// Показать дашборд
function showDashboard() {
    elements.authPage.classList.add('hidden');
    elements.dashboardPage.classList.remove('hidden');
    elements.playerNickname.textContent = AppState.playerNickname;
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
function savePlayerToStorage(id, nickname) {
    AppState.playerId = id;
    AppState.playerNickname = nickname;
    localStorage.setItem('pokemonFightPlayer', JSON.stringify({ id, nickname }));
}

// Загрузка данных игрока из localStorage
function loadPlayerFromStorage() {
    const stored = localStorage.getItem('pokemonFightPlayer');
    if (stored) {
        try {
            const data = JSON.parse(stored);
            AppState.playerId = data.id;
            AppState.playerNickname = data.nickname;
        } catch (e) {
            console.error('Error loading player from storage:', e);
            clearPlayerStorage();
        }
    }
}

// Очистка данных игрока
function clearPlayerStorage() {
    AppState.playerId = null;
    AppState.playerNickname = null;
    localStorage.removeItem('pokemonFightPlayer');
}

// Экспорт функций для использования в других модулях
window.PokemonFight = {
    getState: () => AppState,
    getGameContainer: () => elements.gameContainer
};
