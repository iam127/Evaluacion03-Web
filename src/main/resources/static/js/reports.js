// Sistema de reportes
class ReportSystem {
    async generarReporteInsumos() {
        console.log('Generando reporte de insumos...');

        try {
            const response = await fetch('http://localhost:8080/api/insumos');
            const data = await response.json();
            const insumos = data.data || data;

            const stockBajo = insumos.filter(i => i.stockBajo);
            const valorTotal = insumos.reduce((sum, i) => sum + (i.stock * i.precioCompra), 0);

            let html = `
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <title>Reporte de Insumos</title>
                    <style>
                        body { font-family: Arial, sans-serif; margin: 20px; }
                        h1 { color: #2563eb; text-align: center; }
                        table { width: 100%; border-collapse: collapse; margin-top: 20px; }
                        th { background: #2563eb; color: white; padding: 10px; text-align: left; }
                        td { padding: 8px; border-bottom: 1px solid #ddd; }
                        .stock-bajo { color: #ef4444; font-weight: bold; }
                    </style>
                </head>
                <body>
                    <h1>📦 Reporte de Insumos</h1>
                    <p><strong>Fecha:</strong> ${new Date().toLocaleDateString('es-PE')}</p>
                    <p><strong>Total Insumos:</strong> ${insumos.length}</p>
                    <p><strong>Stock Bajo:</strong> ${stockBajo.length}</p>
                    <p><strong>Valor Total:</strong> S/ ${valorTotal.toFixed(2)}</p>
                    
                    <table>
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Nombre</th>
                                <th>Stock</th>
                                <th>Stock Mínimo</th>
                                <th>Precio</th>
                                <th>Estado</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${insumos.map(i => `
                                <tr>
                                    <td>${i.idInsumo}</td>
                                    <td>${i.nombre}</td>
                                    <td class="${i.stockBajo ? 'stock-bajo' : ''}">${i.stock} ${i.unidadMedida}</td>
                                    <td>${i.stockMinimo} ${i.unidadMedida}</td>
                                    <td>S/ ${i.precioCompra.toFixed(2)}</td>
                                    <td>${i.estado ? '✅ Activo' : '❌ Inactivo'}</td>
                                </tr>
                            `).join('')}
                        </tbody>
                    </table>
                </body>
                </html>
            `;

            const ventana = window.open('', '_blank');
            ventana.document.write(html);
            ventana.document.close();

            setTimeout(() => {
                ventana.print();
            }, 500);

        } catch (error) {
            console.error('Error generando reporte:', error);
            alert('Error al generar el reporte');
        }
    }

    async generarReportePlatos() {
        console.log('Generando reporte de platos...');

        try {
            const response = await fetch('http://localhost:8080/api/platos');
            const data = await response.json();
            const platos = data.data || data;

            let html = `
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <title>Menú del Restaurante</title>
                    <style>
                        body { font-family: Arial, sans-serif; margin: 20px; }
                        h1 { color: #2563eb; text-align: center; }
                        .menu-section { margin: 20px 0; }
                        .menu-section h2 { color: #64748b; }
                        .plato-card { 
                            border: 1px solid #e2e8f0; 
                            padding: 15px; 
                            margin: 10px 0; 
                            border-radius: 8px;
                            display: flex;
                            justify-content: space-between;
                        }
                        .precio { color: #2563eb; font-size: 1.2em; font-weight: bold; }
                    </style>
                </head>
                <body>
                    <h1>🍽️ Menú del Restaurante</h1>
                    <p><strong>Fecha:</strong> ${new Date().toLocaleDateString('es-PE')}</p>
                    
                    ${['ENTRADA', 'FONDO', 'POSTRE', 'BEBIDA'].map(tipo => {
                const platosTipo = platos.filter(p => p.tipo === tipo && p.estado);
                if (platosTipo.length === 0) return '';

                return `
                            <div class="menu-section">
                                <h2>${tipo}S</h2>
                                ${platosTipo.map(p => `
                                    <div class="plato-card">
                                        <div>
                                            <strong>${p.nombre}</strong>
                                            <p>${p.descripcion || ''}</p>
                                        </div>
                                        <div class="precio">S/ ${p.precio.toFixed(2)}</div>
                                    </div>
                                `).join('')}
                            </div>
                        `;
            }).join('')}
                </body>
                </html>
            `;

            const ventana = window.open('', '_blank');
            ventana.document.write(html);
            ventana.document.close();

            setTimeout(() => {
                ventana.print();
            }, 500);

        } catch (error) {
            console.error('Error generando reporte:', error);
            alert('Error al generar el reporte del menú');
        }
    }
}

const reports = new ReportSystem();

console.log('✅ Sistema de reportes cargado');