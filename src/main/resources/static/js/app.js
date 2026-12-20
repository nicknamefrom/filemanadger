const API = '';
let accessToken = localStorage.getItem('accessToken');
let refreshToken = localStorage.getItem('refreshToken');

const authSection = document.getElementById('auth-section');
const appSection = document.getElementById('app-section');
const authMessage = document.getElementById('auth-message');
let cachedFiles = [];
let replaceTargetId = null;

function headers(json = true) {
    const h = {};
    if (json) h['Content-Type'] = 'application/json';
    if (accessToken) h['Authorization'] = 'Bearer ' + accessToken;
    return h;
}

function showAuth(msg, ok) {
    authMessage.textContent = msg;
    authMessage.className = 'message ' + (ok ? 'ok' : 'err');
}

function resetAppUi() {
    cachedFiles = [];
    replaceTargetId = null;
    const tbody = document.querySelector('#files-table tbody');
    if (tbody) tbody.innerHTML = '';

    const aclList = document.getElementById('acl-list');
    if (aclList) {
        aclList.textContent = '';
        aclList.classList.add('hidden');
    }

    ['share-message', 'list-message', 'upload-result'].forEach(id => {
        const el = document.getElementById(id);
        if (el) {
            el.textContent = '';
            el.className = 'message';
        }
    });

    const shareSelect = document.getElementById('share-file-id');
    if (shareSelect) {
        shareSelect.innerHTML = '<option value="">— файл с правом SHARE (★ ваш или общий) —</option>';
    }
    const shareUser = document.getElementById('share-username');
    if (shareUser) shareUser.value = '';
    const revokeUser = document.getElementById('revoke-username');
    if (revokeUser) revokeUser.value = '';

    document.querySelectorAll('input[name="perm"]').forEach(cb => {
        cb.checked = cb.value === 'READ';
    });

    const replaceInput = document.getElementById('replace-file-input');
    if (replaceInput) replaceInput.value = '';
}

function parseJwtPayload(token) {
    if (!token) return null;
    try {
        const base64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
        return JSON.parse(atob(base64));
    } catch {
        return null;
    }
}

function isAdminSession() {
    const payload = parseJwtPayload(accessToken);
    if (!payload) return false;
    if (payload.role === 'ADMIN') return true;
    return Number(payload.accessLevel) === 3;
}

function updateAdminLinkVisibility() {
    const isAdmin = isAdminSession();
    const link = document.getElementById('admin-panel-link');
    if (link) link.classList.toggle('hidden', !isAdmin);
    const algoField = document.getElementById('algorithm-field');
    if (algoField) algoField.classList.toggle('hidden', !isAdmin);
}

function setLoggedIn(username) {
    resetAppUi();
    authSection.classList.add('hidden');
    appSection.classList.remove('hidden');
    document.getElementById('user-label').textContent = 'Пользователь: ' + username;
    updateAdminLinkVisibility();
    loadFiles();
}

function setLoggedOut() {
    accessToken = null;
    refreshToken = null;
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    resetAppUi();
    updateAdminLinkVisibility();
    appSection.classList.add('hidden');
    authSection.classList.remove('hidden');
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

document.getElementById('login-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const username = document.getElementById('username').value.trim();
    const password = document.getElementById('password').value;
    const res = await fetch(API + '/api/auth/login', {
        method: 'POST',
        headers: headers(),
        body: JSON.stringify({ username, password })
    });
    const data = await res.json();
    if (!res.ok) {
        showAuth(data.message || 'Ошибка входа', false);
        return;
    }
    accessToken = data.accessToken;
    refreshToken = data.refreshToken;
    localStorage.setItem('accessToken', accessToken);
    localStorage.setItem('refreshToken', refreshToken);
    showAuth('', true);
    setLoggedIn(username);
});

document.getElementById('logout-btn').addEventListener('click', setLoggedOut);

document.getElementById('upload-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const fd = new FormData();
    fd.append('file', document.getElementById('file-input').files[0]);
    const ttl = document.getElementById('ttl-input').value.trim();
    let url = '/api/files/upload';
    const params = [];
    if (ttl) {
        const sec = parseDurationToSeconds(ttl);
        if (sec === null) {
            document.getElementById('upload-result').textContent = 'Неверный формат срока. Пример: 7:00:00:00 или 0:05:00';
            document.getElementById('upload-result').className = 'message err';
            return;
        }
        params.push('ttl=' + encodeURIComponent(ttl));
    }
    const algoEl = document.getElementById('algorithm-select');
    if (algoEl && isAdminSession() && algoEl.value) {
        params.push('algorithm=' + encodeURIComponent(algoEl.value));
    }
    if (params.length) url += '?' + params.join('&');
    const res = await apiFetch(url, { method: 'POST', headers: headers(false), body: fd });
    const el = document.getElementById('upload-result');
    if (res.ok) {
        const data = await res.json();
        el.textContent = 'Загружено: ' + data.filename + ', алгоритм: ' + data.algorithm
            + ', id: ' + data.id + ', длительность: ' + data.uploadDurationMs + ' мс';
        el.className = 'message ok';
        loadFiles();
    } else {
        el.textContent = 'Ошибка загрузки';
        el.className = 'message err';
    }
});

function showListMessage(msg, ok) {
    let el = document.getElementById('list-message');
    if (!el) {
        el = document.createElement('p');
        el.id = 'list-message';
        el.className = 'message';
        document.getElementById('refresh-list').after(el);
    }
    el.textContent = msg;
    el.className = 'message' + (msg ? (ok ? ' ok' : ' err') : '');
}

async function loadFiles() {
    const res = await apiFetch('/api/files', { headers: headers() });
    const tbody = document.querySelector('#files-table tbody');
    if (!res.ok) {
        let msg = 'Не удалось загрузить список файлов';
        try {
            const err = await res.json();
            if (err.message) msg = err.message;
        } catch (_) { /* ignore */ }
        showListMessage(msg, false);
        return;
    }
    showListMessage('', true);
    tbody.innerHTML = '';
    cachedFiles = await res.json();
    updateShareFileSelect(cachedFiles);
    cachedFiles.forEach(f => {
        const fullName = f.filename || 'file';
        const shortName = truncateFilename(fullName, 32);
        const own = isOwnFile(f);
        const tr = document.createElement('tr');
        tr.innerHTML = `
            <td class="file-name-cell" data-label="Имя">
                <div class="file-title" title="${escapeAttr(fullName)}">${escapeHtml(shortName)}${own ? ' <span class="owner-mark" title="Ваш файл">★</span>' : ''}</div>
                <div class="file-perms" title="Ваши права на файл">${escapeHtml(f.permissions || '—')}</div>
            </td>
            <td class="enc-cell" data-label="Шифрование">${encryptionBadge(f.algorithm)}</td>
            <td class="size-cell" data-label="Размер">${formatSize(f.fileSize)}</td>
            <td class="duration-cell" data-label="Длительность">${formatUploadDuration(f.uploadDurationMs)}</td>
            <td class="expires-cell" data-label="Истекает">${formatExpiresAt(f.expiresAt)}</td>
            <td class="actions-cell" data-label="Действия">
                <div class="file-actions">
                    <button type="button" data-dl="${f.id}">Скачать</button>
                    ${f.canWrite ? `<button type="button" class="btn-replace" data-replace="${f.id}">Заменить</button>` : ''}
                    ${(own || f.canShare) ? `<button type="button" class="btn-share" data-share="${f.id}">Поделиться</button>` : ''}
                    ${f.canDelete ? `<button type="button" class="btn-delete" data-del="${f.id}">Удалить</button>` : ''}
                </div>
            </td>`;
        tbody.appendChild(tr);
    });
    tbody.querySelectorAll('[data-dl]').forEach(btn => {
        btn.addEventListener('click', () => downloadFile(btn.dataset.dl));
    });
    tbody.querySelectorAll('[data-del]').forEach(btn => {
        btn.addEventListener('click', () => deleteFile(btn.dataset.del));
    });
    tbody.querySelectorAll('[data-share]').forEach(btn => {
        btn.addEventListener('click', () => selectFileForShare(btn.dataset.share));
    });
    tbody.querySelectorAll('[data-replace]').forEach(btn => {
        btn.addEventListener('click', () => startReplaceFile(btn.dataset.replace));
    });
}

function startReplaceFile(id) {
    replaceTargetId = id;
    const input = document.getElementById('replace-file-input');
    input.value = '';
    input.click();
}

function canShareFile(f) {
    return f.canShare === true;
}

function updateShareFileSelect(files) {
    const select = document.getElementById('share-file-id');
    const current = select.value;
    select.innerHTML = '<option value="">— выберите файл (★ ваш или с правом SHARE) —</option>';
    files.filter(canShareFile).forEach(f => {
        const opt = document.createElement('option');
        opt.value = f.id;
        const mark = isOwnFile(f) ? '★ ' : '';
        opt.textContent = mark + f.filename + ' (' + f.id.slice(0, 8) + '…)';
        select.appendChild(opt);
    });
    if (current && [...select.options].some(o => o.value === current)) {
        select.value = current;
    }
}

function selectFileForShare(fileId) {
    document.getElementById('share-file-id').value = fileId;
    document.getElementById('share-form').scrollIntoView({ behavior: 'smooth', block: 'start' });
    document.getElementById('share-username').focus();
}

function collectPermissions() {
    return [...document.querySelectorAll('input[name="perm"]:checked')]
        .map(cb => cb.value)
        .join(',');
}

async function downloadFile(id) {
    const res = await apiFetch('/api/files/' + id, { headers: headers(false) });
    if (!res.ok) {
        let msg = 'Нет доступа или файл не найден';
        try {
            const err = await res.json();
            if (err.message) msg = err.message;
        } catch (_) { /* binary or empty */ }
        return alert(msg);
    }
    const blob = await res.blob();
    const disp = res.headers.get('Content-Disposition');
    let name = 'file';
    if (disp) {
        const utf = disp.match(/filename\*=UTF-8''([^;]+)/i);
        const plain = disp.match(/filename="([^"]+)"/i);
        if (utf) name = decodeURIComponent(utf[1]);
        else if (plain) name = plain[1];
    }
    const a = document.createElement('a');
    a.href = URL.createObjectURL(blob);
    a.download = name;
    a.click();
    URL.revokeObjectURL(a.href);
}

async function deleteFile(id) {
    if (!confirm('Удалить файл?')) return;
    showListMessage('Удаление… для больших файлов это может занять до минуты', true);
    const res = await apiFetch('/api/files/' + id, { method: 'DELETE', headers: headers(false) });
    if (!res.ok) {
        let msg = 'Не удалось удалить файл';
        try {
            const err = await res.json();
            if (err.message) msg = err.message;
        } catch (_) { /* ignore */ }
        showListMessage(msg, false);
        return;
    }
    showListMessage('Файл удалён', true);
    loadFiles();
}

document.getElementById('refresh-list').addEventListener('click', loadFiles);

document.getElementById('replace-file-input').addEventListener('change', async (e) => {
    const file = e.target.files[0];
    if (!file || !replaceTargetId) return;
    const fd = new FormData();
    fd.append('file', file);
    const res = await apiFetch('/api/files/' + replaceTargetId, {
        method: 'PUT',
        headers: headers(false),
        body: fd
    });
    replaceTargetId = null;
    if (res.ok) {
        showListMessage('Файл заменён (право WRITE)', true);
        loadFiles();
    } else {
        let msg = 'Не удалось заменить файл';
        try {
            const err = await res.json();
            if (err.message) msg = err.message;
        } catch (_) { /* ignore */ }
        showListMessage(msg, false);
    }
});

function selectedShareFileId() {
    return document.getElementById('share-file-id').value.trim();
}

document.getElementById('acl-list-btn').addEventListener('click', async () => {
    const fileId = selectedShareFileId();
    const el = document.getElementById('acl-list');
    const msg = document.getElementById('share-message');
    if (!fileId) {
        msg.textContent = 'Выберите файл с правом SHARE в списке выше';
        msg.className = 'message err';
        return;
    }
    const res = await apiFetch('/api/files/' + fileId + '/acl', { headers: headers() });
    if (!res.ok) {
        let text = 'Не удалось загрузить ACL';
        try {
            const err = await res.json();
            if (err.message) text = err.message;
        } catch (_) { /* ignore */ }
        msg.textContent = text;
        msg.className = 'message err';
        el.classList.add('hidden');
        return;
    }
    const entries = await res.json();
    if (!entries.length) {
        el.textContent = 'Нет выданных прав (кроме владельца).';
    } else {
        el.textContent = entries.map(e => {
            return e.username + ': ' + e.permissions + ' (' + formatAclExpiry(e.expiresAt) + ')';
        }).join('\n');
    }
    el.classList.remove('hidden');
    msg.textContent = '';
    msg.className = 'message';
});

document.getElementById('acl-revoke-btn').addEventListener('click', async () => {
    const fileId = selectedShareFileId();
    const targetUsername = document.getElementById('revoke-username').value.trim();
    const msg = document.getElementById('share-message');
    if (!fileId || !targetUsername) {
        msg.textContent = 'Укажите файл и имя пользователя';
        msg.className = 'message err';
        return;
    }
    const res = await apiFetch(
        '/api/files/' + fileId + '/share?targetUsername=' + encodeURIComponent(targetUsername),
        { method: 'DELETE', headers: headers(false) }
    );
    if (res.ok) {
        msg.textContent = 'Доступ отозван у «' + targetUsername + '»';
        msg.className = 'message ok';
        document.getElementById('revoke-username').value = '';
        document.getElementById('acl-list-btn').click();
        loadFiles();
    } else {
        let text = 'Не удалось отозвать доступ';
        try {
            const err = await res.json();
            if (err.message) text = err.message;
        } catch (_) { /* ignore */ }
        msg.textContent = text;
        msg.className = 'message err';
    }
});

document.getElementById('share-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const fileId = document.getElementById('share-file-id').value.trim();
    const targetUsername = document.getElementById('share-username').value.trim();
    const permissions = collectPermissions();
    const el = document.getElementById('share-message');
    if (!fileId) {
        el.textContent = 'Выберите файл из списка или нажмите «Поделиться» в таблице';
        el.className = 'message err';
        return;
    }
    if (!permissions) {
        el.textContent = 'Отметьте хотя бы одно право';
        el.className = 'message err';
        return;
    }
    const res = await apiFetch('/api/files/' + fileId + '/share', {
        method: 'POST',
        headers: headers(),
        body: JSON.stringify({ targetUsername, permissions })
    });
    if (res.ok) {
        el.textContent = 'Доступ выдан пользователю «' + targetUsername + '»: ' + permissions;
        el.className = 'message ok';
        document.getElementById('acl-list-btn').click();
    } else {
        let msg = 'Ошибка (нужны права владельца или SHARE на этот файл)';
        try {
            const err = await res.json();
            if (err.message) msg = err.message;
        } catch (_) { /* ignore */ }
        el.textContent = msg;
        el.className = 'message err';
    }
});

function encryptionBadge(algorithm) {
    const raw = algorithm || '';
    const lower = raw.toLowerCase();
    let type = 'aes';
    let label = raw || '—';
    if (lower.includes('gost')) {
        type = 'gost';
        label = 'ГОСТ 28147-89';
    } else if (lower.includes('chacha')) {
        type = 'chacha';
        label = 'ChaCha20-Poly1305';
    } else if (lower.includes('aes')) {
        type = 'aes';
        label = 'AES-256-GCM';
    }
    return `<span class="enc-badge enc-${type}" title="Тип шифрования при загрузке">${escapeHtml(label)}</span>`;
}

function isOwnFile(f) {
    return f.isOwner === true || f.owner === true;
}

function escapeHtml(s) {
    const d = document.createElement('span');
    d.textContent = s;
    return d.innerHTML;
}

function escapeAttr(s) {
    return escapeHtml(s).replace(/"/g, '&quot;');
}

/** Обрезает имя файла для таблицы; полное имя — в атрибуте title */
function truncateFilename(name, maxLen) {
    if (!name || name.length <= maxLen) return name;
    return name.slice(0, maxLen - 1) + '…';
}

function parseDurationToSeconds(input) {
    const parts = input.split(':').map(p => p.trim());
    if (parts.length < 1 || parts.length > 4 || parts.some(p => p === '' || !/^\d+$/.test(p))) {
        return null;
    }
    let days = 0, hours = 0, minutes = 0, seconds = 0;
    if (parts.length === 4) {
        [days, hours, minutes, seconds] = parts.map(Number);
    } else if (parts.length === 3) {
        [hours, minutes, seconds] = parts.map(Number);
    } else if (parts.length === 2) {
        [minutes, seconds] = parts.map(Number);
    } else {
        seconds = Number(parts[0]);
    }
    const total = days * 86400 + hours * 3600 + minutes * 60 + seconds;
    return total > 0 ? total : null;
}

function formatUploadDuration(ms) {
    if (ms == null) return '—';
    return ms + ' мс';
}

function formatAclExpiry(iso) {
    if (!iso) {
        return 'срок как у файла';
    }
    return 'доступ до ' + new Date(iso).toLocaleString('ru-RU');
}

function formatExpiresAt(iso) {
    if (!iso) return '—';
    const d = new Date(iso);
    if (Number.isNaN(d.getTime())) return '—';
    const date = d.toLocaleDateString('ru-RU');
    const time = d.toLocaleTimeString('ru-RU', { hour: '2-digit', minute: '2-digit', second: '2-digit' });
    return `<span class="expires-at"><span class="expires-date">${escapeHtml(date)}</span><span class="expires-time">${escapeHtml(time)}</span></span>`;
}

function formatSize(bytes) {
    if (bytes < 1024) return bytes + ' B';
    if (bytes < 1048576) return (bytes / 1024).toFixed(1) + ' KB';
    return (bytes / 1048576).toFixed(1) + ' MB';
}

if (accessToken) {
    resetAppUi();
    appSection.classList.remove('hidden');
    authSection.classList.add('hidden');
    document.getElementById('user-label').textContent = 'Сессия восстановлена';
    updateAdminLinkVisibility();
    loadFiles();
}
