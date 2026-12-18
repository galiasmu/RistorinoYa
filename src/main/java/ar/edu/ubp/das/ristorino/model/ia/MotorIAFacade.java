package ar.edu.ubp.das.ristorino.model.ia;

import ar.edu.ubp.das.ristorino.beans.Barrio;
import ar.edu.ubp.das.ristorino.beans.ContenidoGenerado;
import ar.edu.ubp.das.ristorino.beans.ContenidoSinGenerar;
import ar.edu.ubp.das.ristorino.beans.FiltrosBusqueda;
import ar.edu.ubp.das.ristorino.beans.RecomendacionGenerada;
import ar.edu.ubp.das.ristorino.beans.Restaurante;
import ar.edu.ubp.das.ristorino.beans.ValorPreferencia;
import ar.edu.ubp.das.ristorino.beans.restaurante.RestauranteExterno;

import java.util.List;

// Motor de IA generativa (Req 34 y 35). Igual que RestauranteFacade, aísla al resto del sistema
// del proveedor de IA: para cambiar de proveedor alcanza con otra implementación de esta interfaz.
public interface MotorIAFacade {

    // Req 35: convierte una frase en lenguaje natural en filtros estructurados
    // (valores de dominio de tipo de cocina, especialidad, estilo, nivel de precio y barrio)
    FiltrosBusqueda interpretarBusqueda(String texto, List<ValorPreferencia> preferencias, List<Barrio> barrios);

    // Req 34: genera el texto promocional de un contenido en español y en inglés,
    // respetando la identidad del restaurante (tono, platos emblemáticos)
    ContenidoGenerado generarContenidoPromocional(ContenidoSinGenerar contenido, RestauranteExterno identidad);

    // Req 36: elige restaurantes para un cliente según sus preferencias y explica por qué, en español y en inglés
    List<RecomendacionGenerada> generarRecomendaciones(List<ValorPreferencia> preferencias, List<Restaurante> restaurantes);
}
