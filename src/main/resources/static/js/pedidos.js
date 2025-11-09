const API_URL = 'http://localhost:8080/api';
let platos = [];
let historial = [];

document.addEventListener('DOMContentLoaded', () => {
    loadPlatos();
    loadHistorial();

    document.getElementById('platoSelect').addEventListener('change', mostrarDetallesPlato);
    document.getElementById('cantidad').addEventListener('input', calcularTotal);
});

async function loadPlatos() {
    try {
        const response = await fetch(`${API_URL}/platos/activos`);
        const data = await response.json();
        platos = data.data || data;

        const select = document.getElementById('platoSelect');
        select.innerHTML = '<option value="">Seleccione un plato...</option>' +
            platos.map(p => `<option value="${p.idPlato}">${p.nombre} - S/ ${p.precio.toFixed(2)}</option>`).join('');
    } catch (error) {
        console.error('Error cargando platos:', error);
    }
}

async function mostrarDetallesPlato() {
    const platoId = document.getElementById('platoSelect').value;

    if (!platoId) {
        document.getElementById('platoInfo').style.display = 'none';
        document.getElementById('insumosRequeridos').innerHTML = `
            <p class="text-center" style="color: var(--secondary);">
                Selecciona un plato para ver los insumos requeridos
            </p>
        `;
        return;
    }

    try {
        const response = await fetch(`${API_URL}/platos/${platoId}`);
        const data = await response.json();
        const plato = data.data || data;

        document.getElementById('platoNombre').textContent = plato.nombre;
        document.getElementById('platoTipo').textContent = plato.tipo;
        document.getElementById('platoPrecio').textContent = plato.precio.toFixed(2);
        document.getElementById('platoInfo').style.display = 'block';

        calcularTotal();

        // Mostrar insumos
        if (plato.insumos && plato.insumos.length > 0) {
            document.getElementById('insumosRequeridos').innerHTML = `
                <table class="table">
                    <thead>
                        <tr>
                            <th>Insumo</th>
                            <th>Cantidad</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${plato.insumos.map(i => `
                            <tr>
                                <td>${i.nombreInsumo}</td>
                                <td>${i.cantidadUsada} ${i.unidadMedida}</td>
                            </tr>
                        `).join('')}
                    </tbody>
                </table>
            `;
        } else {
            document.getElementById('insumosRequeridos').innerHTML = `
                <p class="text-center" style="color: var(--secondary);">
                    Este plato no tiene insumos registrados
                </p>
            `;
        }
    } catch (error) {
        console.error('Error cargando detalles del plato:', error);
    }
}

function calcularTotal() {
    const precio = parseFloat(document.getElementById('platoPrecio').textContent || 0);
    const cantidad = parseInt(document.getElementById('cantidad').value || 0);
    const total = precio * cantidad;
    document.getElementById('platoTotal').textContent = total.toFixed(2);
}

async function procesarPedido(event) {
    event.preventDefault();

    const platoId = document.getElementById('platoSelect').value;
    const cantidad = parseInt(document.getElementById('cantidad').value);
    const platoNombre = document.getElementById('platoNombre').textContent;
    const total = parseFloat(document.getElementById('platoTotal').textContent);

    if (!confirm(`¿Procesar pedido de ${cantidad} ${platoNombre}?`)) {
        return;
    }

    try {
        const response = await fetch(`${API_URL}/platos/${platoId}/pedido?cantidad=${cantidad}`, {
            method: 'POST'
        });

        if (response.ok) {
            // Agregar al historial
            const pedido = {
                hora: new Date().toLocaleTimeString(),
                plato: platoNombre,
                cantidad: cantidad,
                total: total,
                estado: 'Completado'
            };
            historial.unshift(pedido);
            saveHistorial();
            renderHistorial();

            showSuccess(`Pedido procesado exitosamente. Stock actualizado.`);
            document.getElementById('pedidoForm').reset();
            document.getElementById('platoInfo').style.display = 'none';
            document.getElementById('insumosRequeridos').innerHTML = `
                <p class="text-center" style="color: var(--secondary);">
                    Selecciona un plato para ver los insumos requeridos
                </p>
            `;
        } else {
            const error = await response.json();
            showError(error.message || 'Error al procesar el pedido');
        }
    } catch (error) {
        console.error('Error procesando pedido:', error);
        showError('Error al procesar el pedido: ' + error.message);
    }
}

function loadHistorial() {
    const saved = localStorage.getItem('pedidosHistorial');
    if (saved) {
        historial = JSON.parse(saved);
        renderHistorial();
    }
}

function saveHistorial() {
    localStorage.setItem('pedidosHistorial', JSON.stringify(historial));
}

function renderHistorial() {
    const tbody = document.getElementById('historialTable');

    if (historial.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5" class="text-center">No hay pedidos procesados</td></tr>';
        return;
    }

    tbody.innerHTML = historial.map(p => `
        <tr>
            <td>${p.hora}</td>
            <td>${p.plato}</td>
            <td>${p.cantidad}</td>
            <td>S/ ${p.total.toFixed(2)}</td>
            <td><span class="badge badge-success">${p.estado}</span></td>
        </tr>
    `).join('');
}

function clearHistory() {
    if (confirm('¿Estás seguro de limpiar el historial?')) {
        historial = [];
        saveHistorial();
        renderHistorial();
    }
}

function showSuccess(message) {
    alert('✅ ' + message);
}

function showError(message) {
    alert('❌ ' + message);
}