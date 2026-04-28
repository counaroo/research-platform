const API = '/api';

function getToken() {
    const urlParams = new URLSearchParams(window.location.search);
    const urlToken = urlParams.get('token');
    if (urlToken) {
        localStorage.setItem('jwt_token', urlToken);
        window.history.replaceState({}, document.title,
            window.location.pathname);
        return urlToken;
    }
    return localStorage.getItem('jwt_token');
}

function authHeaders() {
    const token = getToken();
    const headers = { 'Content-Type': 'application/json' };
    if (token) headers['Authorization'] = `Bearer ${token}`;
    return headers;
}

async function apiGet(url) {
    const res = await fetch(API + url, {
        credentials: 'include',
        headers: authHeaders()
    });
    if (res.status === 401) {
        window.location.href = '/login';
        return null;
    }
    if (!res.ok) throw new Error(await res.text());
    return res.json();
}

async function apiPost(url, data) {
    const res = await fetch(API + url, {
        method: 'POST',
        credentials: 'include',
        headers: authHeaders(),
        body: JSON.stringify(data)
    });
    if (res.status === 401) {
        window.location.href = '/login';
        return null;
    }
    if (!res.ok) {
        const err = await res.json()
            .catch(() => ({ error: 'Erreur serveur' }));
        throw new Error(err.error || 'Erreur');
    }
    return res.json();
}

async function apiPut(url, data) {
    const res = await fetch(API + url, {
        method: 'PUT',
        credentials: 'include',
        headers: authHeaders(),
        body: data !== undefined ? JSON.stringify(data) : undefined
    });
    if (res.status === 401) {
        window.location.href = '/login';
        return null;
    }
    if (!res.ok) {
        const err = await res.json()
            .catch(() => ({ error: 'Erreur serveur' }));
        throw new Error(err.error || 'Erreur');
    }
    const text = await res.text();
    return text ? JSON.parse(text) : {};
}

async function apiDelete(url) {
    const res = await fetch(API + url, {
        method: 'DELETE',
        credentials: 'include',
        headers: authHeaders()
    });
    if (res.status === 401) {
        window.location.href = '/login';
        return null;
    }
    return res.ok;
}

// ===== Helpers UI =====

function closeModal(id) {
    document.getElementById(id).style.display = 'none';
}

function showAlert(msg, type = 'success') {
    const existing = document.querySelector('.alert-flash');
    if (existing) existing.remove();
    const div = document.createElement('div');
    div.className = `alert alert-${type} alert-flash`;
    const icon = type === 'success' ? 'check-circle' : 'exclamation-circle';
    div.innerHTML =
        `<i class="fas fa-${icon}"></i> ${msg}`;
    const content = document.querySelector('.main-content');
    if (content) content.prepend(div);
    setTimeout(() => div.remove(), 5000);
}

function formatBudget(v) {
    if (!v && v !== 0) return '–';
    return new Intl.NumberFormat('fr-FR').format(v) + ' FCFA';
}

function formatDate(d) {
    if (!d) return '–';
    return new Date(d).toLocaleDateString('fr-FR');
}

function getStatusBadge(status) {
    const labels = {
        EN_COURS: 'En cours',
        TERMINE:  'Terminé',
        SUSPENDU: 'Suspendu'
    };
    return `<span class="badge badge-${(status||'').toLowerCase()}">
                ${labels[status] || status || '–'}
            </span>`;
}

function getProgressBar(v) {
    if (v == null) return '–';
    const cls = v < 33 ? 'progress-low'
        : v < 66 ? 'progress-mid'
            : 'progress-high';
    return `<div style="display:flex;align-items:center;gap:8px">
        <div class="progress-bar">
            <div class="progress-fill ${cls}"
                 style="width:${v}%"></div>
        </div>
        <span>${v}%</span>
    </div>`;
}

function getRoleBadge(role) {
    return `<span class="badge badge-${(role||'user').toLowerCase()}">
                ${role || '–'}
            </span>`;
}