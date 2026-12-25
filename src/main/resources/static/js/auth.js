const API = 'http://localhost:8080';

// Переключение вкладок
function switchTab(tab) {
    document.getElementById('tab-login').classList.toggle('active', tab === 'login');
    document.getElementById('tab-register').classList.toggle('active', tab === 'register');
    document.getElementById('login-form').classList.toggle('hidden', tab !== 'login');
    document.getElementById('register-form').classList.toggle('hidden', tab !== 'register');
}

// Регистрация
document.getElementById('register-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const login = document.getElementById('reg-login').value.trim();
    const password = document.getElementById('reg-password').value;
    const errEl = document.getElementById('register-error');
    errEl.textContent = '';

    try {
        const res = await fetch(`${API}/auth/sign-up`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ login, password })
        });
        if (res.ok) {
            alert('Регистрация успешна! Теперь войдите.');
            switchTab('login');
        } else {
            errEl.textContent = 'Не удалось зарегистрироваться (логин занят?)';
        }
    } catch (err) {
        errEl.textContent = 'Ошибка сети: ' + err.message;
    }
});

// Вход
document.getElementById('login-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const login = document.getElementById('login-login').value.trim();
    const password = document.getElementById('login-password').value;
    const errEl = document.getElementById('login-error');
    errEl.textContent = '';

    try {
        const res = await fetch(`${API}/auth/sign-in`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ login, password })
        });

        if (!res.ok) {
            errEl.textContent = 'Неверный логин или пароль';
            return;
        }

        const data = await res.json(); // { type, accessToken, refreshToken }
        localStorage.setItem('tokenType', data.type);
        localStorage.setItem('accessToken', 'Bearer ' + data.accessToken);
        localStorage.setItem('refreshToken', 'Bearer ' + data.refreshToken);

        const res2 = await fetch(`${API}/auth/getUserInfoByToken`, {
                method: 'GET',
                headers: { 'Authorization': `${localStorage.getItem('accessToken')}` }
            });


         if (!res2.ok) {
            localStorage.clear();
             errEl.textContent = 'Ошибка при получении информации о пользователе';
             return;
         }

         const data2 = await res2.json();
         localStorage.setItem('userId', data2.id);

//        document.cookie = `authHeader=${encodeURIComponent(authHeader)}; path=/; SameSite=Lax`;
        window.location.href = 'game.html';
    } catch (err) {
        errEl.textContent = 'Ошибка сети: ' + err.message;
    }
});