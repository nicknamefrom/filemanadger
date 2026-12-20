const API = '';
let accessToken = localStorage.getItem('accessToken');
let refreshToken = localStorage.getItem('refreshToken');
let users = [];

const LEVEL_LABELS = {
    1: '1 — обычный',
    2: '2 — ГОСТ',
    3: '3 — админ'
};

function levelLabel(level) {
    return LEVEL_LABELS[level] || String(level);
}

function headers(json = true) {
    const h = {};
    if (json) h['Content-Type'] = 'application/json';
    if (accessToken) h['Authorization'] = 'Bearer ' + accessToken;
    return h;
}

function parseJwtPayload(token) {
    try {
        const base64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
        return JSON.parse(atob(base64));
    } catch {
        return null;
    }
}

function showMessage(msg, ok) {
    const el = document.getElementById('admin-message');
    el.textContent = msg;
    el.className = 'message ' + (ok ? 'ok' : 'err');
}

async function apiFetch(url, options = {}) {
    let res = await fetch(API + url, options);
    if (res.status === 401 && refreshToken) {
        const refreshed = await fetch(API + '/api/auth/refresh', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ refreshToken })
        });
        if (refreshed.ok) {
            const data = await refreshed.json();
            accessToken = data.accessToken;
            refreshToken = data.refreshToken;
            localStorage.setItem('accessToken', accessToken);
            localStorage.setItem('refreshToken', refreshToken);
            options.headers = { ...options.headers, Authorization: 'Bearer ' + accessToken };
            res = await fetch(API + url, options);
        }
    }
    return res;
}

function requireAdmin() {
    if (!accessToken) {
        window.location.href = '/';
        return false;
    }
    const payload = parseJwtPayload(accessToken);
    if (!payload || payload.role !== 'ADMIN') {
        showMessage('Доступ только для администратора', false);
        setTimeout(() => { window.location.href = '/'; }, 1500);
        return false;
    }
    return true;
}

function renderUsersTable() {
    const tbody = document.querySelector('#users-table tbody');
    tbody.innerHTML = '';
    users.forEach(u => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
            <td>${escapeHtml(u.username)}</td>
            <td>${escapeHtml(u.role)}</td>
            <td><strong>${levelLabel(u.accessLevel)}</strong></td>`;
        tr.addEventListener('click', () => selectUser(u));
        tr.style.cursor = 'pointer';
        tbody.appendChild(tr);
    });
}

function updateUserSelect() {
    const select = document.getElementById('user-select');
    const current = select.value;
    select.innerHTML = '<option value="">— выберите пользователя —</option>';
    users.forEach(u => {
        const opt = document.createElement('option');
        opt.value = u.id;
        opt.textContent = u.username + ' (' + levelLabel(u.accessLevel) + ', ' + u.role + ')';
        select.appendChild(opt);
    });
    if (current) select.value = current;
}

function isSystemAdmin(u) {
    return u.role === 'ADMIN';
}

function syncFormForUser(u) {
    const form = document.getElementById('access-form');
    const saveBtn = document.getElementById('access-save-btn');
    const levelSelect = document.getElementById('access-level');
    if (!u) {
        saveBtn.disabled = false;
        levelSelect.disabled = false;
        return;
    }
    document.getElementById('user-select').value = u.id;
    if (isSystemAdmin(u)) {
        levelSelect.value = '3';
        levelSelect.disabled = true;
        saveBtn.disabled = true;
        showMessage('Учётную запись ADMIN нельзя изменять', false);
        return;
    }
    levelSelect.disabled = false;
    saveBtn.disabled = false;
    levelSelect.value = String(Math.min(u.accessLevel, 2));
    showMessage('', true);
}

function selectUser(u) {
    syncFormForUser(u);
}

async function loadUsers() {
    const res = await apiFetch('/api/admin/users', { headers: headers() });
    if (res.status === 403 || res.status === 401) {
        showMessage('Нет прав администратора', false);
        return;
    }
    if (!res.ok) {
        showMessage('Не удалось загрузить пользователей', false);
        return;
    }
    users = await res.json();
    renderUsersTable();
    updateUserSelect();
}

document.getElementById('user-select').addEventListener('change', () => {
    const id = document.getElementById('user-select').value;
    const u = users.find(x => x.id === id);
    syncFormForUser(u || null);
});

document.getElementById('access-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const userId = document.getElementById('user-select').value;
    const level = parseInt(document.getElementById('access-level').value, 10);
    if (!userId) {
        showMessage('Выберите пользователя', false);
        return;
    }
    const target = users.find(x => x.id === userId);
    if (target && isSystemAdmin(target)) {
        showMessage('Нельзя изменять учётную запись администратора', false);
        return;
    }
    if (level < 1 || level > 2) {
        showMessage('Можно назначить только уровень 1 или 2', false);
        return;
    }
    const res = await apiFetch('/api/admin/users/' + userId + '/access-level', {
        method: 'PUT',
        headers: headers(),
        body: JSON.stringify({ accessLevel: level })
    });
    if (res.ok) {
        const updated = await res.json();
        showMessage('Уровень для «' + updated.username + '» сохранён: ' + levelLabel(updated.accessLevel), true);
        await loadUsers();
        document.getElementById('user-select').value = updated.id;
    } else {
        let msg = 'Ошибка сохранения';
        try {
            const err = await res.json();
            if (err.message) msg = err.message;
        } catch (_) { /* ignore */ }
        showMessage(msg, false);
    }
});

document.getElementById('logout-btn').addEventListener('click', () => {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    window.location.href = '/';
});

function escapeHtml(s) {
    const d = document.createElement('span');
    d.textContent = s;
    return d.innerHTML;
}

function isAdminSession() {
    const payload = parseJwtPayload(accessToken);
    if (!payload) return false;
    if (payload.role === 'ADMIN') return true;
    return Number(payload.accessLevel) === 3;
}

async function initAdminPage() {
    const denied = document.getElementById('admin-denied');
    const app = document.getElementById('admin-app');
    if (!accessToken) {
        denied.textContent = 'Войдите как администратор';
        window.location.href = '/';
        return;
    }
    if (!isAdminSession()) {
        denied.textContent = 'Нужна роль ADMIN. Выйдите и войдите снова под admin.';
        app.classList.add('hidden');
        setTimeout(() => { window.location.href = '/'; }, 2500);
        return;
    }
    const res = await apiFetch('/api/admin/users/access', { headers: headers() });
    if (!res.ok) {
        denied.textContent = res.status === 403
            ? 'Нет прав. Выйдите и войдите снова под учёткой admin.'
            : 'Ошибка доступа (' + res.status + ').';
        app.classList.add('hidden');
        if (res.status === 403 || res.status === 401) {
            setTimeout(() => { window.location.href = '/'; }, 2500);
        }
        return;
    }
    denied.textContent = '';
    app.classList.remove('hidden');
    await loadUsers();
}

initAdminPage();
