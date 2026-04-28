let allProjects = [];

async function init() {
    await loadProjects();
}

async function loadProjects() {
    try {
        allProjects = await apiGet('/projects') || [];
        renderProjects(allProjects);
    } catch(e) {
        document.getElementById('projectsBody').innerHTML =
            `<tr><td colspan="7" class="text-center"
                style="color:#e53e3e;padding:30px">
                <i class="fas fa-exclamation-circle"></i>
                Erreur : ${e.message}
            </td></tr>`;
    }
}

function renderProjects(projects) {
    const tbody = document.getElementById('projectsBody');
    if (!projects.length) {
        tbody.innerHTML =
            `<tr><td colspan="7" class="text-center"
                style="padding:40px;color:#718096">
                <i class="fas fa-inbox fa-2x"
                   style="display:block;margin-bottom:10px"></i>
                Aucun projet trouvé
            </td></tr>`;
        return;
    }
    tbody.innerHTML = projects.map(p => `
        <tr>
            <td>
                <strong>${p.title}</strong>
                ${p.institution
        ? `<br><small style="color:#718096">
                        <i class="fas fa-university"></i>
                        ${p.institution}</small>`
        : ''}
            </td>
            <td>${p.domainName || '–'}</td>
            <td>${getStatusBadge(p.status)}</td>
            <td>${p.responsibleName || '–'}</td>
            <td>${getProgressBar(p.progressPercentage)}</td>
            <td>${p.estimatedBudget
        ? formatBudget(p.estimatedBudget) : '–'}</td>
            <td style="white-space:nowrap">
                <button class="btn btn-sm btn-secondary"
                    onclick="editProject(${p.id})">
                    <i class="fas fa-edit"></i>
                </button>
                <button class="btn btn-sm btn-danger"
                    onclick="deleteProject(${p.id},
                    '${p.title.replace(/'/g,"\\'")}')">
                    <i class="fas fa-trash"></i>
                </button>
            </td>
        </tr>
    `).join('');
}

function filterProjects() {
    const search = document.getElementById('searchInput')
        .value.toLowerCase();
    const status = document.getElementById('statusFilter').value;
    const domain = document.getElementById('domainFilter').value;

    const filtered = allProjects.filter(p =>
        (!search ||
            (p.title||'').toLowerCase().includes(search) ||
            (p.description||'').toLowerCase().includes(search) ||
            (p.institution||'').toLowerCase().includes(search)) &&
        (!status || p.status === status) &&
        (!domain || p.domainName === domain)
    );
    renderProjects(filtered);
}

function openCreateModal() {
    document.getElementById('modalTitle').innerHTML =
        '<i class="fas fa-plus"></i> Nouveau projet';
    document.getElementById('projectId').value = '';
    document.getElementById('pTitle').value        = '';
    document.getElementById('pDescription').value  = '';
    document.getElementById('pStartDate').value    = '';
    document.getElementById('pEndDate').value      = '';
    document.getElementById('pStatus').value       = 'EN_COURS';
    document.getElementById('pBudget').value       = '';
    document.getElementById('pProgress').value     = '';
    document.getElementById('pInstitution').value  = '';
    const dom = document.getElementById('pDomain');
    if (dom) dom.value = '';
    const resp = document.getElementById('pResponsible');
    if (resp) resp.value = '';
    document.getElementById('projectModal').style.display = 'flex';
}

function editProject(id) {
    const p = allProjects.find(x => x.id === id);
    if (!p) return;

    document.getElementById('modalTitle').innerHTML =
        '<i class="fas fa-edit"></i> Modifier le projet';
    document.getElementById('projectId').value       = p.id;
    document.getElementById('pTitle').value          = p.title        || '';
    document.getElementById('pDescription').value    = p.description  || '';
    document.getElementById('pStartDate').value      = p.startDate    || '';
    document.getElementById('pEndDate').value        = p.endDate      || '';
    document.getElementById('pStatus').value         = p.status       || 'EN_COURS';
    document.getElementById('pBudget').value         = p.estimatedBudget   || '';
    document.getElementById('pProgress').value       = p.progressPercentage || '';
    document.getElementById('pInstitution').value    = p.institution   || '';

    const dom = document.getElementById('pDomain');
    if (dom && p.domainId) dom.value = p.domainId;

    const resp = document.getElementById('pResponsible');
    if (resp && p.responsibleId) resp.value = p.responsibleId;

    document.getElementById('projectModal').style.display = 'flex';
}

async function saveProject() {
    const title = document.getElementById('pTitle').value.trim();
    if (!title) {
        showAlert('Le titre est obligatoire', 'danger');
        return;
    }

    const data = {
        title,
        description:        document.getElementById('pDescription').value,
        startDate:          document.getElementById('pStartDate').value   || null,
        endDate:            document.getElementById('pEndDate').value     || null,
        status:             document.getElementById('pStatus').value,
        estimatedBudget:    parseFloat(document.getElementById('pBudget').value)    || null,
        progressPercentage: parseFloat(document.getElementById('pProgress').value)  || null,
        institution:        document.getElementById('pInstitution').value,
        domainId:           parseInt(document.getElementById('pDomain')?.value)     || null,
        responsibleId:      parseInt(document.getElementById('pResponsible')?.value)|| null,
        participantIds:     []
    };

    const id = document.getElementById('projectId').value;

    try {
        if (id) {
            await apiPut(`/projects/${id}`, data);
            showAlert('Projet modifié avec succès');
        } else {
            await apiPost('/projects', data);
            showAlert('Projet créé avec succès');
        }
        closeModal('projectModal');
        await loadProjects();
    } catch(e) {
        showAlert('Erreur : ' + e.message, 'danger');
    }
}

async function deleteProject(id, title) {
    if (!confirm(`Supprimer "${title}" ?\nCette action est irréversible.`))
        return;
    try {
        await apiDelete(`/projects/${id}`);
        showAlert('Projet supprimé');
        await loadProjects();
    } catch(e) {
        showAlert('Erreur : ' + e.message, 'danger');
    }
}

async function importCsv() {
    const fileInput = document.getElementById('csvFile');
    if (!fileInput.files[0]) {
        showAlert('Sélectionnez un fichier CSV', 'danger');
        return;
    }
    const formData = new FormData();
    formData.append('file', fileInput.files[0]);
    try {
        const token = getToken();
        const res = await fetch('/api/import/csv', {
            method: 'POST',
            credentials: 'include',
            headers: token
                ? { 'Authorization': `Bearer ${token}` } : {},
            body: formData
        });
        const result = await res.json();
        document.getElementById('csvResult').innerHTML =
            `<div class="alert alert-${result.success
                ? 'success' : 'danger'}" style="margin-top:12px">
                <i class="fas fa-${result.success
                ? 'check' : 'times'}-circle"></i>
                ${result.message}
            </div>`;
        if (result.success) {
            await loadProjects();
            setTimeout(() => closeModal('csvModal'), 2500);
        }
    } catch(e) {
        showAlert('Erreur import : ' + e.message, 'danger');
    }
}

document.addEventListener('DOMContentLoaded', init);