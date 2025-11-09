const API_URL = 'http://localhost:8080/api';
let allInsumos = [];
let currentFilter = 'all';

document.addEventListener('DOMContentLoaded', () => {
    loadInsumos();

    // Cargar preferencia de modo oscuro
    if (localStorage.getItem('darkMode') === 'true') {
        document.body.classList.add('dark-mode');
        const icon = document.getElementById('darkModeIcon');
        if (icon) icon.className = 'fas fa-sun';
    }
});

async function loadInsumos() {
    try {
        notify.info('Cargando insumos...', 1500);
        const response = await fetch(`${API_URL}/insumos`);
        const data = await response.json();
        allInsumos = data.data || data;
        renderInsumos(allInsumos);
        notify.success(`${allInsumos.length} insumos cargados`, 2000);
    } catch (error) {
        console.error('Error cargando insumos:', error);
        notify.error('Error al cargar los insumos');
    }
}

function renderInsumos(insumos) {
    const tbody = document.getElementById('insumosTableBody');
    const totalCount = document.getElementById('totalCount');

    totalCount.textContent = `${insumos.length} insumos`;

    if (!insumos || insumos.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="9" class="text-center">
                    <i class="fas fa-inbox"></i> No hay insumos registrados
                </td>
            </tr>
        `;
        return;
    }

    tbody.innerHTML = insumos.map(insumo => `
        <tr>
            <td>${insumo.idInsumo}</td>
            <td><strong>${insumo.nombre}</strong></td>
            <td>${insumo.unidadMedida}</td>
            <td>
                <span class="${insumo.stockBajo ? 'badge badge-danger' : ''}">
                    ${insumo.stock} ${insumo.unidadMedida}
                    ${insumo.stockBajo ? ' ⚠️' : ''}
                </span>
            </td>
            <td>${insumo.stockMinimo} ${insumo.unidadMedida}</td>
            <td>S/ ${insumo.precioCompra.toFixed(2)}</td>
            <td><strong>S/ ${(insumo.stock * insumo.precioCompra).toFixed(2)}</strong></td>
            <td>
                <span class="badge ${insumo.estado ? 'badge-success' : 'badge-danger'}">
                    ${insumo.estado ? 'Activo' : 'Inactivo'}
                </span>
            </td>
            <td>
                <button class="btn" onclick="editInsumo(${insumo.idInsumo})"
                        style="background: var(--info); color: white; padding: 0.25rem 0.5rem;" 
                        title="Editar">
                    <i class="fas fa-edit"></i>
                </button>
                <button class="btn" onclick="toggleEstado(${insumo.idInsumo})"
                        style="background: ${insumo.estado ? 'var(--warning)' : 'var(--success)'}; 
                               color: white; padding: 0.25rem 0.5rem;"
                        title="${insumo.estado ? 'Desactivar' : 'Activar'}">
                    <i class="fas fa-${insumo.estado ? 'ban' : 'check'}"></i>
                </button>
            </td>
        </tr>
    `).join('');
}

async function filterInsumos(filter) {
    currentFilter = filter;
    let endpoint = '/insumos';

    if (filter === 'activos') {
        endpoint = '/insumos/activos';
    } else if (filter === 'stock-bajo') {
        endpoint = '/insumos/stock-bajo';
    }

    try {
        const response = await fetch(`${API_URL}${endpoint}`);
        const data = await response.json();
        allInsumos = data.data || data;
        applyFilters();
    } catch (error) {
        console.error('Error filtrando insumos:', error);
        notify.error('Error al filtrar insumos');
    }
}

function applyFilters() {
    const searchTerm = document.getElementById('searchInput').value.toLowerCase();
    const unidad = document.getElementById('filterUnidad').value;
    const precioMin = parseFloat(document.getElementById('filterPrecioMin').value) || 0;
    const precioMax = parseFloat(document.getElementById('filterPrecioMax').value) || Infinity;

    const filtered = allInsumos.filter(insumo => {
        const matchSearch = insumo.nombre.toLowerCase().includes(searchTerm);
        const matchUnidad = !unidad || insumo.unidadMedida === unidad;
        const matchPrecio = insumo.precioCompra >= precioMin && insumo.precioCompra <= precioMax;

        return matchSearch && matchUnidad && matchPrecio;
    });

    renderInsumos(filtered);
}

function openModal() {
    document.getElementById('modalTitle').textContent = 'Nuevo Insumo';
    document.getElementById('insumoForm').reset();
    document.getElementById('insumoId').value = '';
    document.getElementById('insumoModal').classList.add('active');
}

function closeModal() {
    document.getElementById('insumoModal').classList.remove('active');
}

async function editInsumo(id) {
    try {
        const response = await fetch(`${API_URL}/insumos/${id}`);
        const data = await response.json();
        const insumo = data.data || data;

        document.getElementById('modalTitle').textContent = 'Editar Insumo';
        document.getElementById('insumoId').value = insumo.idInsumo;
        document.getElementById('nombre').value = insumo.nombre;
        document.getElementById('unidadMedida').value = insumo.unidadMedida;
        document.getElementById('stock').value = insumo.stock;
        document.getElementById('stockMinimo').value = insumo.stockMinimo;
        document.getElementById('precioCompra').value = insumo.precioCompra;

        document.getElementById('insumoModal').classList.add('active');
    } catch (error) {
        console.error('Error cargando insumo:', error);
        notify.error('Error al cargar el insumo');
    }
}

async function saveInsumo(event) {
    event.preventDefault();

    const id = document.getElementById('insumoId').value;
    const insumo = {
        nombre: document.getElementById('nombre').value,
        unidadMedida: document.getElementById('unidadMedida').value,
        stock: parseFloat(document.getElementById('stock').value),
        stockMinimo: parseFloat(document.getElementById('stockMinimo').value),
        precioCompra: parseFloat(document.getElementById('precioCompra').value)
    };

    try {
        const url = id ? `${API_URL}/insumos/${id}` : `${API_URL}/insumos`;
        const method = id ? 'PUT' : 'POST';

        const response = await fetch(url, {
            method: method,
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(insumo)
        });

        if (response.ok) {
            notify.success(id ? 'Insumo actualizado correctamente' : 'Insumo creado correctamente');
            closeModal();
            loadInsumos();
        } else {
            const errorData = await response.json();
            notify.error(errorData.message || 'Error al guardar el insumo');
        }
    } catch (error) {
        console.error('Error guardando insumo:', error);
        notify.error('Error al guardar el insumo');
    }
}

async function toggleEstado(id) {
    if (!confirm('¿Está seguro de cambiar el estado de este insumo?')) {
        return;
    }

    try {
        const response = await fetch(`${API_URL}/insumos/${id}/estado`, {
            method: 'PATCH'
        });

        if (response.ok) {
            notify.success('Estado actualizado correctamente');
            loadInsumos();
        } else {
            notify.error('Error al cambiar el estado');
        }
    } catch (error) {
        console.error('Error cambiando estado:', error);
        notify.error('Error al cambiar el estado');
    }
}

function toggleDarkMode() {
    document.body.classList.toggle('dark-mode');
    const icon = document.getElementById('darkModeIcon');
    icon.className = document.body.classList.contains('dark-mode') ? 'fas fa-sun' : 'fas fa-moon';
    localStorage.setItem('darkMode', document.body.classList.contains('dark-mode'));
}