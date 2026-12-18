package ar.edu.ubp.das.ristorino.model.rest;

import ar.edu.ubp.das.ristorino.beans.DisponibilidadCriteria;
import ar.edu.ubp.das.ristorino.beans.Restaurante;
import ar.edu.ubp.das.ristorino.beans.RestauranteConfig;
import ar.edu.ubp.das.ristorino.beans.restaurante.*;
import ar.edu.ubp.das.ristorino.components.RestClientFactory;
import ar.edu.ubp.das.ristorino.model.RestauranteFacade;
import ar.edu.ubp.das.ristorino.utils.Httpful;
import com.google.gson.reflect.TypeToken;
import jakarta.ws.rs.HttpMethod;

import java.util.List;

// Facade REST: llama a los endpoints de los restaurantes REST (Bella Pizza, Fábrica Burger) con Httpful
public class RestauranteRestFacadeImpl implements RestauranteFacade {

    private final RestClientFactory restClientFactory;
    private final RestauranteConfig config;
    private final Restaurante restaurante;

    public RestauranteRestFacadeImpl(RestClientFactory restClientFactory, RestauranteConfig config, Restaurante restaurante) {
        this.restClientFactory = restClientFactory;
        this.config = config;
        this.restaurante = restaurante;
    }

    @Override
    public RestauranteExterno obtenerRestaurante() {
        return nuevoCliente()
                .path("/restaurante")
                .method(HttpMethod.GET)
                .execute(RestauranteExterno.class);
    }

    @Override
    public List<PlatoExterno> obtenerMenu() {
        try {
            List<PlatoExterno> platos = nuevoCliente()
                    .path("/restaurante/menu")
                    .method(HttpMethod.GET)
                    .execute(new TypeToken<List<PlatoExterno>>() {}.getType());

            System.out.println("Menu recibido de " + restaurante.getRazonSocial() + ": " + platos.size());
            return platos;
        } catch (Exception e) {
            throw new RuntimeException("Error obteniendo Menu desde REST: " + e.getMessage(), e);
        }
    }

    @Override
    public List<SucursalExterna> obtenerSucursales() {
        try {
            List<SucursalExterna> sucursales = nuevoCliente()
                    .path("/sucursales")
                    .method(HttpMethod.GET)
                    .execute(new TypeToken<List<SucursalExterna>>() {}.getType());

            System.out.println("Sucursales recibidas de " + restaurante.getRazonSocial() + ": " + sucursales.size());
            return sucursales;
        } catch (Exception e) {
            throw new RuntimeException("Error obteniendo sucursales desde REST: " + e.getMessage(), e);
        }
    }

    @Override
    public List<DisponibilidadExterna> consultarDisponibilidad(int nroSucursal, DisponibilidadCriteria criteria) {
        return nuevoCliente()
                .path("/sucursales/" + nroSucursal + "/disponibilidad")
                .method(HttpMethod.POST)
                .post(criteria)
                .execute(new TypeToken<List<DisponibilidadExterna>>() {}.getType());
    }

    @Override
    public ReservaExternaResponse registrarReserva(ReservaExternaRequest reserva) {
        return nuevoCliente()
                .path("/reservas")
                .method(HttpMethod.POST)
                .post(reserva)
                .execute(ReservaExternaResponse.class);
    }

    @Override
    public ReservaExternaResponse cancelarReserva(String codReserva) {
        return nuevoCliente()
                .path("/reservas/" + codReserva + "/cancelacion")
                .method(HttpMethod.PUT)
                .put(null)
                .execute(ReservaExternaResponse.class);
    }

    @Override
    public ReservaExternaResponse modificarReserva(String codReserva, ReservaExternaRequest reserva) {
        return nuevoCliente()
                .path("/reservas/" + codReserva + "/modificacion")
                .method(HttpMethod.PUT)
                .put(reserva)
                .execute(ReservaExternaResponse.class);
    }

    @Override
    public List<ContenidoExterno> obtenerContenidos() {
        try {
            List<ContenidoExterno> contenidos = nuevoCliente()
                    .path("/contenidos")
                    .method(HttpMethod.GET)
                    .execute(new TypeToken<List<ContenidoExterno>>() {}.getType());

            System.out.println("Contenidos recibidos de " + restaurante.getRazonSocial() + ": " + contenidos.size());
            return contenidos;
        } catch (Exception e) {
            throw new RuntimeException("Error obteniendo contenidos desde REST: " + e.getMessage(), e);
        }
    }

    @Override
    public ClickExternoResponse notificarClick(ClickExternoRequest click) {
        return nuevoCliente()
                .path("/contenidos/clics")
                .method(HttpMethod.POST)
                .post(click)
                .execute(ClickExternoResponse.class);
    }

    @Override
    public PedidoExternoResponse registrarPedido(PedidoExternoRequest pedido) {
        return nuevoCliente()
                .path("/pedidos")
                .method(HttpMethod.POST)
                .post(pedido)
                .execute(PedidoExternoResponse.class);
    }

    @Override
    public PedidoExternoResponse modificarPedido(String codPedido, PedidoExternoRequest pedido) {
        return nuevoCliente()
                .path("/pedidos/" + codPedido)
                .method(HttpMethod.PUT)
                .put(pedido)
                .execute(PedidoExternoResponse.class);
    }

    @Override
    public PedidoExternoResponse cancelarPedido(String codPedido) {
        return nuevoCliente()
                .path("/pedidos/" + codPedido + "/cancelacion")
                .method(HttpMethod.PUT)
                .put(null)
                .execute(PedidoExternoResponse.class);
    }

    @Override
    public ResenaExternaResponse registrarResena(ResenaExternaRequest resena) {
        return nuevoCliente()
                .path("/resenas")
                .method(HttpMethod.POST)
                .post(resena)
                .execute(ResenaExternaResponse.class);
    }

    // Httpful acumula el path, por eso se crea uno nuevo por operación
    private Httpful nuevoCliente() {
        return restClientFactory.createRestClient(config.getUrlServicio(), config.getToken());
    }
}
