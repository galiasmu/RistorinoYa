package ar.edu.ubp.das.ristorino.services;

import ar.edu.ubp.das.ristorino.beans.*;
import ar.edu.ubp.das.ristorino.beans.restaurante.DisponibilidadExterna;
import ar.edu.ubp.das.ristorino.model.RestauranteFacade;

import java.util.List;

// Interfaz del service de restaurantes: datos, sucursales, menú, disponibilidad, facade y admin; la usan los resources y los otros services
public interface RestauranteService {

    List<Restaurante> getRestaurantes();

    Restaurante getRestaurante(int nroRestaurante);

    List<Sucursal> getSucursales(int nroRestaurante, String codIdioma);

    List<Plato> getPlatos(int nroRestaurante);

    int actualizarMenu(int nroRestaurante);

    List<DisponibilidadExterna> consultarDisponibilidad(int nroRestaurante, int nroSucursal, DisponibilidadCriteria criteria);

    // Req 45: devuelve cuántas sucursales se guardaron
    int actualizarSucursales(int nroRestaurante);

    // Crea la facade (REST o SOAP) del restaurante a partir de su configuración en la BD
    RestauranteFacade obtenerFacade(int nroRestaurante);

    // Req 11: trae la descripción del restaurante y la guarda en el portal
    void actualizarRestaurante(int nroRestaurante);

    // Administración de restaurantes (Req 25 a 28)
    List<RestauranteAdmin> getRestaurantesAdmin();

    Integer insRestaurante(RestauranteAdmin restaurante);

    void modificarRestaurante(int nroRestaurante, RestauranteAdmin restaurante);

    void bajaRestaurante(int nroRestaurante);
}
