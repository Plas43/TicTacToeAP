const API = 'http://localhost:8080';

const authHeader = localStorage.getItem('accessToken');
const userId = localStorage.getItem('userId');

if (!authHeader || !userId) {
    window.location.href = 'index.html';
}

let currentGameUuid = null;

// ---------- Утилиты ----------
function authHeaders(extra = {}) {
    return { 'Authorization': authHeader, ...extra };
}

async function apiFetch(path, options = {}) {
    const res = await fetch(API + path, {
        ...options,
        headers: authHeaders(options.headers || {})
    });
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
            // Бэкенд возвращает toString() вида FrontUser{uuidAsString='...', login='...'}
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
            li.innerHTML = `<span>${g.uuid}</span>`;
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
renderBoard(null, '');