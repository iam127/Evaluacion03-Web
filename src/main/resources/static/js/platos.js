const API_URL = 'http://localhost:8080/api';
let allPlatos = [];

document.addEventListener('DOMContentLoaded', () => {
    loadPlatos();

    // Cargar preferencia de modo oscuro
    if (localStorage.getItem('darkMode') === 'true') {
        document.body.classList.add('dark-mode');
        const icon = document.getElementById('darkModeIcon');
        if (icon) icon.className = 'fas fa-sun';
    }
});

async function loadPlatos() {
    try {
        notify.info('Cargando platos...', 1500);
        const response = await fetch(`${API_URL}/platos`);
        const data = await response.json();
        allPlatos = data.data || data;
        renderPlatos(allPlatos);
        notify.success(`${allPlatos.length} platos cargados`, 2000);
    } catch (error) {
        console.error('Error cargando platos:', error);
        notify.error('Error al cargar los platos');
    }
}

function renderPlatos(platos) {
    const grid = document.getElementById('platosGrid');

    if (!platos || platos.length === 0) {
        grid.innerHTML = `
            <div class="text-center" style="grid-column: 1/-1;">
                <i class="fas fa-inbox" style="font-size: 3rem; color: var(--secondary);"></i>
                <p>No hay platos registrados</p>
            </div>
        `;
        return;
    }

    grid.innerHTML = platos.map(plato => `
        <div class="card" style="cursor: pointer; transition: all 0.3s;" 
             onmouseenter="this.style.transform='translateY(-5px)'" 
             onmouseleave="this.style.transform='translateY(0)'">
            <div class="card-body">
                <div style="display: flex; justify-content: space-between; align-items: start; margin-bottom: 1rem;">
                    <h3 style="font-size: 1.25rem; margin: 0;">${plato.nombre}</h3>
                    <span class="badge ${getTipoBadgeClass(plato.tipo)}">${plato.tipo}</span>
                </div>
                <p style="color: var(--secondary); font-size: 0.9rem; margin-bottom: 1rem; min-height: 40px;">
                    ${plato.descripcion || 'Sin descripción'}
                </p>
                <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 1rem;">
                    <span style="font-size: 1.5rem; font-weight: bold; color: var(--primary);">
                        S/ ${plato.precio.toFixed(2)}
                    </span>
                    <span class="badge ${plato.estado ? 'badge-success' : 'badge-danger'}">
                        ${plato.estado ? 'Disponible' : 'No disponible'}
                    </span>
                </div>
                <div style="display: flex; gap: 0.5rem;">
                    <button class="btn btn-primary" onclick="event.stopPropagation(); editPlato(${plato.idPlato})"
                            style="flex: 1; padding: 0.5rem;">
                        <i class="fas fa-edit"></i> Editar
                    </button>
                    <button class="btn" onclick="event.stopPropagation(); toggleEstado(${plato.idPlato})"
                            style="background: ${plato.estado ? 'var(--warning)' : 'var(--success)'}; 
                                   color: white; flex: 1; padding: 0.5rem;">
                        <i class="fas fa-${plato.estado ? 'ban' : 'check'}"></i>
                        ${plato.estado ? 'Desactivar' : 'Activar'}
                    </button>
                </div>
            </div>
        </div>
    `).join('');
}

function getTipoBadgeClass(tipo) {
    const classes = {
        'ENTRADA': 'badge-warning',
        'FONDO': 'badge-success',
        'POSTRE': 'badge-danger',
        'BEBIDA': 'badge-info'
    };
    return classes[tipo] || 'badge-primary';
}

async function filterPlatos(filter) {
    let endpoint = '/platos';

    if (filter === 'activos') {
        endpoint = '/platos/activos';
    } else if (filter !== 'all') {
        endpoint = `/platos/tipo/${filter}`;
    }

    try {
        const response = await fetch(`${API_URL}${endpoint}`);
        const data = await response.json();
        allPlatos = data.data || data;
        renderPlatos(allPlatos);
    } catch (error) {
        console.error('Error filtrando platos:', error);
        notify.error('Error al filtrar platos');
    }
}

function searchPlatos() {
    const searchTerm = document.getElementById('searchInput').value.toLowerCase();
    const filtered = allPlatos.filter(plato =>
        plato.nombre.toLowerCase().includes(searchTerm) ||
        plato.descripcion?.toLowerCase().includes(searchTerm)
    );
    renderPlatos(filtered);
}

function openModal() {
    document.getElementById('modalTitle').textContent = 'Nuevo Plato';
    document.getElementById('platoForm').reset();
    document.getElementById('platoId').value = '';
    document.getElementById('platoModal').classList.add('active');
}

function closeModal() {
    document.getElementById('platoModal').classList.remove('active');
}

async function editPlato(id) {
    try {
        const response = await fetch(`${API_URL}/platos/${id}`);
        const data = await response.json();
        const plato = data.data || data;

        document.getElementById('modalTitle').textContent = 'Editar Plato';
        document.getElementById('platoId').value = plato.idPlato;
        document.getElementById('nombre').value = plato.nombre;
        document.getElementById('tipo').value = plato.tipo;
        document.getElementById('precio').value = plato.precio;
        document.getElementById('descripcion').value = plato.descripcion || '';

        document.getElementById('platoModal').classList.add('active');
    } catch (error) {
        console.error('Error cargando plato:', error);
        notify.error('Error al cargar el plato');
    }
}

async function savePlato(event) {
    event.preventDefault();

    const id = document.getElementById('platoId').value;
    const plato = {
        nombre: document.getElementById('nombre').value,
        tipo: document.getElementById('tipo').value,
        precio: parseFloat(document.getElementById('precio').value),
        descripcion: document.getElementById('descripcion').value
    };

    try {
        const url = id ? `${API_URL}/platos/${id}` : `${API_URL}/platos`;
        const method = id ? 'PUT' : 'POST';

        const response = await fetch(url, {
            method: method,
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(plato)
        });

        if (response.ok) {
            notify.success(id ? 'Plato actualizado correctamente' : 'Plato creado correctamente');
            closeModal();
            loadPlatos();
        } else {
            const errorData = await response.json();
            notify.error(errorData.message || 'Error al guardar el plato');
        }
    } catch (error) {
        console.error('Error guardando plato:', error);
        notify.error('Error al guardar el plato');
    }
}

async function toggleEstado(id) {
    if (!confirm('¿Está seguro de cambiar el estado de este plato?')) {
        return;
    }

    try {
        const response = await fetch(`${API_URL}/platos/${id}/estado`, {
            method: 'PATCH'
        });

        if (response.ok) {
            notify.success('Estado actualizado correctamente');
            loadPlatos();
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