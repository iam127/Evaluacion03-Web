package com.tecsup.restaurante.menu.util;

public class AppConstants {

    // Estados
    public static final Boolean ESTADO_ACTIVO = true;
    public static final Boolean ESTADO_INACTIVO = false;

    // Mensajes de éxito
    public static final String MSG_CREADO_EXITOSO = "Registro creado exitosamente";
    public static final String MSG_ACTUALIZADO_EXITOSO = "Registro actualizado exitosamente";
    public static final String MSG_ELIMINADO_EXITOSO = "Registro eliminado exitosamente";
    public static final String MSG_ESTADO_CAMBIADO = "Estado cambiado exitosamente";

    // Mensajes de error
    public static final String MSG_NO_ENCONTRADO = "Registro no encontrado";
    public static final String MSG_YA_EXISTE = "El registro ya existe";
    public static final String MSG_ERROR_SERVIDOR = "Error interno del servidor";
    public static final String MSG_VALIDACION_ERROR = "Errores de validación en los datos";

    // Alertas de Stock
    public static final String MSG_STOCK_BAJO = "Stock bajo. Por favor reabastecer";
    public static final String MSG_STOCK_INSUFICIENTE = "Stock insuficiente para procesar el pedido";

    // Valores por defecto
    public static final int PAGINA_POR_DEFECTO = 0;
    public static final int TAMANO_PAGINA_POR_DEFECTO = 10;
    public static final String ORDENAR_POR_DEFECTO = "id";
    public static final String DIRECCION_ORDEN_DEFECTO = "asc";

    // Formatos
    public static final String FORMATO_FECHA = "dd/MM/yyyy";
    public static final String FORMATO_FECHA_HORA = "dd/MM/yyyy HH:mm:ss";

    // Límites
    public static final int LONGITUD_MAXIMA_NOMBRE = 100;
    public static final int LONGITUD_MAXIMA_DESCRIPCION = 500;
    public static final int DECIMALES_PRECIO = 2;

    // Roles (para futuro uso con Spring Security)
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_CHEF = "CHEF";
    public static final String ROLE_MESERO = "MESERO";

    private AppConstants() {
        // Constructor privado para prevenir instanciación
    }
}