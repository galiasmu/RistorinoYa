package ar.edu.ubp.das.ristorino.utils;

// Constantes del portal: tipos de servicio, estados, tipos de costo y códigos de reglas
public class Constantes {

    public static final String REST = "REST";
    public static final String SOAP = "SOAP";

    public static final String MENSAJE_ERROR_CONFIGURACION_SERVICIO = "Configuración inválida o tipo de servicio no soportado para ";
    public static final String MENSAJE_IA_PENDIENTE = "La integración con el motor de IA todavía no está implementada";

    public static final String CONFIRMADA = "CONFIRMADA";
    public static final String RECHAZADA = "RECHAZADA";
    public static final String CANCELADA = "CANCELADA";
    public static final String MODIFICADA = "MODIFICADA";

    // Pedidos (Req 19, 20 y 41 a 43) y reseñas (Req 22 y 47)
    public static final String CONFIRMADO = "CONFIRMADO";
    public static final String CANCELADO = "CANCELADO";
    public static final String MODIFICADO = "MODIFICADO";
    public static final String REGISTRADA = "REGISTRADA";


    public static final String COSTO_RESERVA = "RESERVA";
    public static final String COSTO_CLICK = "CLICK";

    // Reglas del portal que configura el administrador (tabla reglas_portal, Req 30)
    public static final String REGLA_MAX_COMENSALES = "MAX_COMENSALES";
    public static final String REGLA_DIAS_VIGENCIA_PROMOS = "DIAS_VIGENCIA_PROMOS";

    public static final String IDIOMA_POR_DEFECTO = "es";
}
