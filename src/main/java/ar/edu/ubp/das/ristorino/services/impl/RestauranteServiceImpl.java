package ar.edu.ubp.das.ristorino.services.impl;

import ar.edu.ubp.das.ristorino.beans.*;
import ar.edu.ubp.das.ristorino.beans.restaurante.DisponibilidadExterna;
import ar.edu.ubp.das.ristorino.beans.restaurante.PlatoExterno;
import ar.edu.ubp.das.ristorino.beans.restaurante.RestauranteExterno;
import ar.edu.ubp.das.ristorino.beans.restaurante.SucursalExterna;
import ar.edu.ubp.das.ristorino.components.RestauranteFacadeFactory;
import ar.edu.ubp.das.ristorino.model.RestauranteFacade;
import ar.edu.ubp.das.ristorino.repositories.RestauranteRepository;
import ar.edu.ubp.das.ristorino.services.RestauranteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

// Lógica de restaurantes: lee de la base, sincroniza con cada restaurante y elige su facade
@Service
@Transactional
public class RestauranteServiceImpl implements RestauranteService {

    @Autowired
    private RestauranteFacadeFactory restauranteFacadeFactory;

    @Autowired
    private RestauranteRepository restauranteRepository;

    @Override
    public List<Restaurante> getRestaurantes() {
        return restauranteRepository.getRestaurantes();
    }

    @Override
    public Restaurante getRestaurante(int nroRestaurante) {
        return restauranteRepository.getRestaurante(nroRestaurante);
    }

    @Override
    public List<Sucursal> getSucursales(int nroRestaurante, String codIdioma) {
        return restauranteRepository.getSucursales(nroRestaurante, codIdioma);
    }

    @Override
    public List<Plato> getPlatos(int nroRestaurante) {
        return restauranteRepository.getPlatos(nroRestaurante);
    }

    // Req 14/37: se consulta en tiempo real al sistema del restaurante
    @Override
    public List<DisponibilidadExterna> consultarDisponibilidad(int nroRestaurante, int nroSucursal, DisponibilidadCriteria criteria) {
        return obtenerFacade(nroRestaurante).consultarDisponibilidad(nroSucursal, criteria);
    }

    // Req 45: trae las sucursales del restaurante y las guarda en la BD del portal
    @Override
    public int actualizarSucursales(int nroRestaurante) {
        int guardadas = 0;
        for (SucursalExterna sucursal : obtenerFacade(nroRestaurante).obtenerSucursales()) {
            try {
                restauranteRepository.insUpdSucursal(nroRestaurante, sucursal);
                guardadas++;
            } catch (Exception e) {
                System.err.println("Error al guardar la sucursal " + sucursal.getNroSucursal() + ": " + e.getMessage());
            }
        }
        return guardadas;
    }

    @Override
    public int actualizarMenu(int nroRestaurante) {
        int guardadas = 0;
        for (PlatoExterno platoExterno : obtenerFacade(nroRestaurante).obtenerMenu()) {
            try {
                restauranteRepository.insUpdPlato(nroRestaurante, platoExterno);
                guardadas++;
            } catch (Exception e) {
                System.err.println("Error al guardar el menu " + platoExterno.getNroPlato() + ": " + e.getMessage());
            }
        }
        return guardadas;
    }

    @Override
    public void actualizarRestaurante(int nroRestaurante) {
        RestauranteExterno restaurante =
                obtenerFacade(nroRestaurante).obtenerRestaurante();
        restauranteRepository.updDescripcion(nroRestaurante, restaurante.getDescripcion());
    }

    // Req 25 a 28: administración de restaurantes. Dar de alta es cargar filas en configuracion_restaurantes:
    // la Factory ya sabe crear la facade REST o SOAP con esos datos, sin tocar código
    @Override
    public List<RestauranteAdmin> getRestaurantesAdmin() {
        return restauranteRepository.getRestaurantesAdmin();
    }

    @Override
    public Integer insRestaurante(RestauranteAdmin restaurante) {
        return restauranteRepository.insRestaurante(restaurante);
    }

    @Override
    public void modificarRestaurante(int nroRestaurante, RestauranteAdmin restaurante) {
        restauranteRepository.updRestaurante(nroRestaurante, restaurante);
    }

    @Override
    public void bajaRestaurante(int nroRestaurante) {
        restauranteRepository.bajaRestaurante(nroRestaurante);
    }

    @Override
    public RestauranteFacade obtenerFacade(int nroRestaurante) {
        return restauranteFacadeFactory.createFacade(obtenerConfiguracionRestaurante(nroRestaurante), getRestauranteExistente(nroRestaurante));
    }

    private Restaurante getRestauranteExistente(int nroRestaurante) {
        Restaurante restaurante = restauranteRepository.getRestaurante(nroRestaurante);
        if (restaurante == null) {
            throw new RuntimeException("No existe el restaurante número " + nroRestaurante);
        }
        return restaurante;
    }

    private RestauranteConfig obtenerConfiguracionRestaurante(int nroRestaurante) {
        return restauranteRepository.findRestauranteConfig(nroRestaurante).orElseThrow(() ->
                new RuntimeException("No se encontró la configuración del restaurante número " + nroRestaurante));
    }
}
