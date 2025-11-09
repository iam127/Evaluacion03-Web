// API Base URL
const API_URL = 'http://localhost:8080/api';

// Función para hacer peticiones GET
async function fetchData(endpoint) {
    try {
        const response = await fetch(`${API_URL}${endpoint}`);
        const data = await response.json();
        return data.data || data;
    } catch (error) {
        console.error('Error fetching data:', error);
        return null;
    }
}

// Cargar datos del dashboard
async function loadDashboard() {
    // Cargar total de insumos
    const insumos = await fetchData('/insumos');
    if (insumos) {
        document.getElementById('totalInsumos').textContent = insumos.length;

        // Calcular valor del inventario
        const valorTotal = insumos.reduce((sum, i) => sum + (i.stock * i.precioCompra), 0);
        document.getElementById('valorInventario').textContent = `S/ ${valorTotal.toFixed(2)}`;
    }

    // Cargar insumos con stock bajo
    const stockBajo = await fetchData('/insumos/stock-bajo');
    if (stockBajo) {
        document.getElementById('stockBajo').textContent = stockBajo.length;
        renderStockBajo(stockBajo);

        if (stockBajo.length > 0) {
            notify.warning(`Hay ${stockBajo.length} insumo(s) con stock bajo`);
        }
    }

    // Cargar total de platos
    const platos = await fetchData('/platos');
    if (platos) {
        document.getElementById('totalPlatos').textContent = platos.length;
        renderPlatos(platos.slice(0, 5));

        // Calcular precio promedio
        const precioPromedio = platos.reduce((sum, p) => sum + p.precio, 0) / platos.length;
        document.getElementById('precioPromedio').textContent = `S/ ${precioPromedio.toFixed(2)}`;

        // Crear gráficos
        await createCharts(platos);
    }

    // Cargar platos activos
    const platosActivos = await fetchData('/platos/activos');
    if (platosActivos) {
        document.getElementById('platosActivos').textContent = platosActivos.length;
    }

    notify.success('Dashboard cargado correctamente', 2000);
}

// Renderizar tabla de stock bajo
function renderStockBajo(insumos) {
    const tbody = document.getElementById('stockBajoTable');
    if (!insumos || insumos.length === 0) {
        tbody.innerHTML = '<tr><td colspan="4" class="text-center">No hay insumos con stock bajo</td></tr>';
        return;
    }

    tbody.innerHTML = insumos.slice(0, 5).map(insumo => `
        <tr>
            <td>${insumo.nombre}</td>
            <td>${insumo.stock} ${insumo.unidadMedida}</td>
            <td>${insumo.stockMinimo} ${insumo.unidadMedida}</td>
            <td><span class="badge badge-danger">Stock Bajo</span></td>
        </tr>
    `).join('');
}

// Renderizar tabla de platos
function renderPlatos(platos) {
    const tbody = document.getElementById('platosTable');
    if (!platos || platos.length === 0) {
        tbody.innerHTML = '<tr><td colspan="4" class="text-center">No hay platos disponibles</td></tr>';
        return;
    }

    tbody.innerHTML = platos.map(plato => `
        <tr>
            <td>${plato.nombre}</td>
            <td><span class="badge badge-primary">${plato.tipo}</span></td>
            <td>S/ ${plato.precio.toFixed(2)}</td>
            <td><span class="badge ${plato.estado ? 'badge-success' : 'badge-danger'}">
                ${plato.estado ? 'Activo' : 'Inactivo'}
            </span></td>
        </tr>
    `).join('');
}

// Crear gráficos
async function createCharts(platos) {
    if (!platos) return;

    // Gráfico de Distribución por Tipo
    const tipoCount = {};
    platos.forEach(plato => {
        tipoCount[plato.tipo] = (tipoCount[plato.tipo] || 0) + 1;
    });

    new Chart(document.getElementById('platosTipoChart'), {
        type: 'doughnut',
        data: {
            labels: Object.keys(tipoCount),
            datasets: [{
                data: Object.values(tipoCount),
                backgroundColor: [
                    '#f59e0b', // ENTRADA
                    '#10b981', // FONDO
                    '#ec4899', // POSTRE
                    '#06b6d4'  // BEBIDA
                ]
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: true,
            plugins: {
                legend: {
                    position: 'bottom'
                }
            }
        }
    });

    // Gráfico Top 5 Platos Más Caros
    const topPlatos = platos
        .sort((a, b) => b.precio - a.precio)
        .slice(0, 5);

    new Chart(document.getElementById('platosCarosChart'), {
        type: 'bar',
        data: {
            labels: topPlatos.map(p => p.nombre.length > 20 ? p.nombre.substring(0, 20) + '...' : p.nombre),
            datasets: [{
                label: 'Precio (S/)',
                data: topPlatos.map(p => p.precio),
                backgroundColor: '#2563eb'
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: true,
            plugins: {
                legend: {
                    display: false
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: {
                        callback: function(value) {
                            return 'S/ ' + value;
                        }
                    }
                }
            }
        }
    });
}

// Modo oscuro
function toggleDarkMode() {
    document.body.classList.toggle('dark-mode');
    const icon = document.getElementById('darkModeIcon');
    icon.className = document.body.classList.contains('dark-mode') ? 'fas fa-sun' : 'fas fa-moon';
    localStorage.setItem('darkMode', document.body.classList.contains('dark-mode'));
}

// Cargar preferencia de modo oscuro
if (localStorage.getItem('darkMode') === 'true') {
    document.body.classList.add('dark-mode');
    const icon = document.getElementById('darkModeIcon');
    if (icon) icon.className = 'fas fa-sun';
}

// Cargar datos al cargar la página
if (window.location.pathname === '/' || window.location.pathname === '/index.html') {
    document.addEventListener('DOMContentLoaded', loadDashboard);
}