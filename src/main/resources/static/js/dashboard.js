const COLORS = [
    '#4299e1','#48bb78','#ed8936','#9f7aea',
    '#38b2ac','#fc8181','#f6ad55','#68d391'
];

async function loadDashboard() {
    try {
        const data = await apiGet('/stats/dashboard');
        if (!data) return;
        renderKPIs(data);
        renderCharts(data);
    } catch(e) {
        console.error('Erreur dashboard:', e);
    }
}

function renderKPIs(data) {
    document.getElementById('totalProjects').textContent =
        data.totalProjects;

    const enCours = data.projectsByStatus['EN_COURS'] || 0;
    document.getElementById('projectsEnCours').textContent = enCours;

    document.getElementById('avgProgress').textContent =
        data.averageProgress.toFixed(1) + '%';

    document.getElementById('totalBudget').textContent =
        new Intl.NumberFormat('fr-FR', { notation: 'compact' })
            .format(data.totalBudget);
}

function renderCharts(data) {

    // Graphique 1 — Projets par domaine (barres)
    const domains = data.projectsByDomain;
    new Chart(document.getElementById('chartDomain'), {
        type: 'bar',
        data: {
            labels: Object.keys(domains),
            datasets: [{
                label: 'Nombre de projets',
                data: Object.values(domains),
                backgroundColor: COLORS,
                borderRadius: 6
            }]
        },
        options: {
            responsive: true,
            plugins: { legend: { display: false } },
            scales: { y: { beginAtZero: true, ticks: { stepSize: 1 } } }
        }
    });

    // Graphique 2 — Statuts (camembert)
    const statuts = data.projectsByStatus;
    const statutLabels = {
        EN_COURS: 'En cours',
        TERMINE:  'Terminé',
        SUSPENDU: 'Suspendu'
    };
    new Chart(document.getElementById('chartStatus'), {
        type: 'doughnut',
        data: {
            labels: Object.keys(statuts)
                .map(k => statutLabels[k] || k),
            datasets: [{
                data: Object.values(statuts),
                backgroundColor: ['#4299e1','#48bb78','#f6ad55'],
                borderWidth: 2
            }]
        },
        options: {
            responsive: true,
            plugins: { legend: { position: 'bottom' } }
        }
    });

    // Graphique 3 — Évolution temporelle (courbe)
    const years = data.projectsByYear;
    new Chart(document.getElementById('chartYear'), {
        type: 'line',
        data: {
            labels: Object.keys(years),
            datasets: [{
                label: 'Projets démarrés',
                data: Object.values(years),
                borderColor: '#4299e1',
                backgroundColor: 'rgba(66,153,225,0.1)',
                fill: true,
                tension: 0.4,
                pointRadius: 5,
                pointBackgroundColor: '#4299e1'
            }]
        },
        options: {
            responsive: true,
            scales: {
                y: { beginAtZero: true, ticks: { stepSize: 1 } }
            }
        }
    });

    // Graphique 4 — Charge des participants (barres horizontales)
    const participants = data.projectsByParticipant;
    const topN = Object.entries(participants).slice(0, 10);
    new Chart(document.getElementById('chartParticipant'), {
        type: 'bar',
        data: {
            labels: topN.map(e => e[0]),
            datasets: [{
                label: 'Nombre de projets',
                data: topN.map(e => e[1]),
                backgroundColor: COLORS,
                borderRadius: 6
            }]
        },
        options: {
            indexAxis: 'y',
            responsive: true,
            plugins: { legend: { display: false } },
            scales: {
                x: { beginAtZero: true, ticks: { stepSize: 1 } }
            }
        }
    });
}

document.addEventListener('DOMContentLoaded', loadDashboard);