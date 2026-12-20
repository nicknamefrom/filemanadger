document.getElementById('register-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const username = document.getElementById('reg-username').value.trim();
    const password = document.getElementById('reg-password').value;
    const el = document.getElementById('auth-message');

    const res = await fetch('/api/auth/register', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password })
    });
    const data = await res.json();

    if (res.ok) {
        el.textContent = 'Аккаунт создан. Сейчас откроется страница входа…';
        el.className = 'message ok';
        setTimeout(() => {
            window.location.href = '/index.html';
        }, 1500);
        return;
    }

    el.textContent = data.message || 'Ошибка регистрации';
    el.className = 'message err';
});
