async function loadUsers() {
    try {
        const users = await apiGet('/users') || [];
        const tbody = document.getElementById('usersBody');
        if (!users.length) {
            tbody.innerHTML =
                `<tr><td colspan="6" class="text-center"
                    style="padding:30px;color:#718096">
                    Aucun utilisateur trouvé
                </td></tr>`;
            return;
        }
        tbody.innerHTML = users.map(u => `
            <tr>
                <td>${u.id}</td>
                <td><strong>${u.username}</strong></td>
                <td>${u.fullName || '–'}</td>
                <td>${u.email   || '–'}</td>
                <td>${getRoleBadge(u.role)}</td>
                <td>
                    <select class="form-control"
                        style="width:auto;display:inline-block"
                        onchange="updateRole(${u.id}, this.value)">
                        <option value="USER"
                            ${u.role==='USER' ? 'selected' : ''}>
                            USER
                        </option>
                        <option value="MANAGER"
                            ${u.role==='MANAGER' ? 'selected' : ''}>
                            MANAGER
                        </option>
                        <option value="ADMIN"
                            ${u.role==='ADMIN' ? 'selected' : ''}>
                            ADMIN
                        </option>
                    </select>
                    <button class="btn btn-sm btn-danger"
                        onclick="deleteUser(${u.id},'${u.username}')">
                        <i class="fas fa-trash"></i>
                    </button>
                </td>
            </tr>
        `).join('');
    } catch(e) {
        console.error('Erreur chargement utilisateurs:', e);
    }
}

function openCreateUserModal() {
    document.getElementById('userModal').style.display = 'flex';
}

async function createUser() {
    const data = {
        username: document.getElementById('uUsername').value,
        password: document.getElementById('uPassword').value,
        fullName: document.getElementById('uFullName').value,
        email:    document.getElementById('uEmail').value,
        roleName: document.getElementById('uRole').value
    };
    try {
        await apiPost('/users', data);
        showAlert('Utilisateur créé avec succès');
        closeModal('userModal');
        await loadUsers();
    } catch(e) {
        showAlert('Erreur : ' + e.message, 'danger');
    }
}

async function updateRole(id, roleName) {
    try {
        const token = getToken();
        await fetch(`/api/users/${id}/role?roleName=${roleName}`, {
            method: 'PUT',
            credentials: 'include',
            headers: token
                ? { 'Authorization': `Bearer ${token}` } : {}
        });
        showAlert('Rôle mis à jour');
        await loadUsers();
    } catch(e) {
        showAlert('Erreur : ' + e.message, 'danger');
    }
}

async function deleteUser(id, username) {
    if (!confirm(`Supprimer "${username}" ?`)) return;
    try {
        await apiDelete(`/users/${id}`);
        showAlert('Utilisateur supprimé');
        await loadUsers();
    } catch(e) {
        showAlert('Erreur : ' + e.message, 'danger');
    }
}

document.addEventListener('DOMContentLoaded', loadUsers);