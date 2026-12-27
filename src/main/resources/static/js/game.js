const API = 'http://localhost:8080';

let authHeader = localStorage.getItem('accessToken');
let refreshToken = localStorage.getItem('refreshToken');
const userId = localStorage.getItem('userId');

if (!authHeader || !userId) {
    window.location.href = 'index.html';
}

let currentGameUuid = null;

// ---------- Утилиты ----------
function authHeaders(extra = {}) {
    return { 'Authorization': authHeader, ...extra };
}

function escapeHtml(str) {
    return String(str)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

// ---------- Обновление токенов ----------
async function refreshTokens() {
    if (!refreshToken) {
        throw new Error('Нет refresh-токена');
    }

    const res = await fetch(API + '/auth/refresh-access', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ refreshToken })
    });

    if (!res.ok) {
        throw new Error('Не удалось обновить токен');
    }

    const data = await res.json();
    // JwtResponse: { type, accessToken, refreshToken }
    authHeader = data.type + ' ' + data.accessToken;
    localStorage.setItem('accessToken', authHeader);

    if (data.refreshToken) {
        refreshToken = data.refreshToken;
        localStorage.setItem('refreshToken', refreshToken);
    }
}

// ---------- apiFetch с автоматическим обновлением токена ----------
let refreshPromise = null;

async function apiFetch(path, options = {}) {
    const makeRequest = () => fetch(API + path, {
        ...options,
        headers: authHeaders(options.headers || {})
    });

    let res = await makeRequest();

    // Если 401 — пробуем обновить токен и повторить запрос один раз
    if (res.status === 401) {
        if (!refreshPromise) {
            refreshPromise = refreshTokens().finally(() => { refreshPromise = null; });
        }

        try {
            await refreshPromise;
        } catch (e) {
            logout();
            throw e;
        }

        // Повторяем запрос с новым access-токеном
        res = await makeRequest();
    }

    return res;
}

function showError(msg) {
    document.getElementById('panel-error').textContent = msg;
}

function logout() {
    localStorage.clear();
    window.location.href = 'index.html';
}

// ---------- Информация о пользователе ----------
async function loadUserInfo() {
    try {
        const res = await apiFetch(`/auth/getUserInfo?uuid=${encodeURIComponent(userId)}`);
        if (res.ok) {
            const text = await res.text();
            const m = text.match(/login='([^']*)'/);
            document.getElementById('user-info').textContent =
                'Вы: ' + (m ? m[1] : userId);
        }
    } catch (_) {
        document.getElementById('user-info').textContent = 'Вы: ' + userId;
    }
}

// ---------- Создание / подключение ----------
async function createGame() {
    showError('');
    const vsComputer = document.getElementById('vs-computer').checked;
    try {
        const res = await apiFetch(
            `/createNewGame?isComputerGame=${vsComputer}&userUuid=${encodeURIComponent(userId)}`,
            { method: 'POST' }
        );
        if (!res.ok) { showError('Не удалось создать игру'); return; }
        const uuid = (await res.text()).replace(/"/g, '');
        currentGameUuid = uuid;
        document.getElementById('current-game-uuid').textContent = uuid;
        await loadGame();
        await loadGames();
    } catch (e) {
        showError('Ошибка сети: ' + e.message);
    }
}

async function joinGame() {
    showError('');
    const gameUuid = document.getElementById('join-uuid').value.trim();
    if (!gameUuid) { showError('Введите UUID игры'); return; }

    try {
        const res = await apiFetch(
            `/userJoinsGame?userUuid=${encodeURIComponent(userId)}&gameUuid=${encodeURIComponent(gameUuid)}`,
            { method: 'PUT' }
        );
        if (!res.ok) {
            showError(await res.text());
            return;
        }
        currentGameUuid = gameUuid;
        document.getElementById('current-game-uuid').textContent = gameUuid;
        await loadGame();
    } catch (e) {
        showError('Ошибка сети: ' + e.message);
    }
}

// ---------- Список игр ----------
async function loadGames() {
    const list = document.getElementById('games-list');
    list.innerHTML = 'Загрузка...';
    try {
        const res = await apiFetch('/getAllGames');
        if (!res.ok) { list.innerHTML = '<li>Ошибка загрузки</li>'; return; }
        const games = await res.json();
        list.innerHTML = '';
        games.forEach(g => {
            const li = document.createElement('li');
            li.innerHTML = `<span>${escapeHtml(g.uuid)}</span>`;
            li.onclick = () => {
                currentGameUuid = g.uuid;
                document.getElementById('current-game-uuid').textContent = g.uuid;
                loadGame();
            };
            list.appendChild(li);
        });
    } catch (e) {
        list.innerHTML = '<li>Ошибка сети</li>';
    }
}

// ---------- Лучшие игроки ----------
async function loadTopPlayers() {
    const list = document.getElementById('top-players-list');
    const nInput = document.getElementById('top-players-n');
    const n = Math.max(1, parseInt(nInput.value, 10) || 10);

    list.innerHTML = 'Загрузка...';

    try {
        const res = await apiFetch(`/getTopPlayers?N=${encodeURIComponent(n)}`);

        if (!res.ok) {
            list.innerHTML = '<li>Ошибка загрузки</li>';
            return;
        }

        const players = await res.json();

        if (!players || players.length === 0) {
            list.innerHTML = '<li class="empty">Пока нет игроков</li>';
            return;
        }

        list.innerHTML = '';
        players.forEach((p, idx) => {
            const li = document.createElement('li');
            li.className = 'top-player-item';
            li.innerHTML = `
                <span class="top-player-rank">${idx + 1}</span>
                <span class="top-player-login">${escapeHtml(p.login || p.uuid)}</span>
                <span class="top-player-rating">${Number(p.rating).toFixed(2)}</span>
            `;
            list.appendChild(li);
        });
    } catch (e) {
        list.innerHTML = '<li>Ошибка сети</li>';
    }
}

// ---------- Отрисовка поля ----------
function renderBoard(boardAsList, message) {
    const boardEl = document.getElementById('board');
    boardEl.innerHTML = '';
    document.getElementById('game-message').textContent = message || '';

    for (let r = 0; r < 3; r++) {
        for (let c = 0; c < 3; c++) {
            const val = boardAsList?.[r]?.[c] ?? '';
            const cell = document.createElement('div');
            cell.className = 'cell';
            if (val === 'X') cell.classList.add('x');
            if (val === 'O') cell.classList.add('o');
            cell.textContent = val;
            cell.onclick = () => makeMove(r, c);
            boardEl.appendChild(cell);
        }
    }
}

// ---------- Загрузка конкретной игры ----------
async function loadGame() {
    if (!currentGameUuid) { showError('Сначала выберите игру'); return; }
    try {
        const res = await apiFetch(`/getGameByUuid/${encodeURIComponent(currentGameUuid)}`);
        if (!res.ok) { showError('Игра не найдена'); return; }
        const game = await res.json();
        renderBoard(game.boardAsList, game.message);
    } catch (e) {
        showError('Ошибка сети: ' + e.message);
    }
}

// ---------- Ход ----------
async function makeMove(row, col) {
    if (!currentGameUuid) return;
    try {
        const res = await apiFetch('/makeMove', {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ gameUuid: currentGameUuid, row, col })
        });

        if (!res.ok) {
            document.getElementById('game-message').textContent =
                await res.text();
            return;
        }

        const game = await res.json();
        renderBoard(game.boardAsList, game.message);
    } catch (e) {
        showError('Ошибка сети: ' + e.message);
    }
}

// ---------- Инициализация ----------
loadUserInfo();
loadGames();
loadTopPlayers();
renderBoard(null, '');