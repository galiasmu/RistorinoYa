package ar.edu.ubp.das.ristorino.model.soap;

import ar.edu.ubp.das.ristorino.beans.DisponibilidadCriteria;
import ar.edu.ubp.das.ristorino.beans.ReservaRequest;
import ar.edu.ubp.das.ristorino.beans.Restaurante;
import ar.edu.ubp.das.ristorino.beans.RestauranteConfig;
import ar.edu.ubp.das.ristorino.beans.restaurante.*;
import ar.edu.ubp.das.ristorino.components.SOAPClientFactory;
import ar.edu.ubp.das.ristorino.model.RestauranteFacade;
import ar.edu.ubp.das.ristorino.utils.SOAPClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Facade SOAP: llama a las operaciones de los restaurantes SOAP (Perukai, Sabores del Norte) con SOAPClient
public class RestauranteSoapFacadeImpl implements RestauranteFacade {

    private final SOAPClientFactory soapClientFactory;
    private final RestauranteConfig config;
    private final Restaurante restaurante;

    public RestauranteSoapFacadeImpl(SOAPClientFactory soapClientFactory, RestauranteConfig config, Restaurante restaurante) {
        this.soapClientFactory = soapClientFactory;
        this.config = config;
        this.restaurante = restaurante;
    }

    @Override
    public RestauranteExterno obtenerRestaurante() {
        return clienteParaOperacion("obtenerRestaurante")
                .callServiceForObject(RestauranteExterno.class, "obtenerRestauranteResponse");
    }

    @Override
    public List<SucursalExterna> obtenerSucursales() {
        try {
            List<SucursalExterna> sucursales = clienteParaOperacion("obtenerSucursales")
                    .callServiceForList(SucursalExterna.class, "obtenerSucursalesResponse");

            System.out.println("Sucursales recibidas de " + restaurante.getRazonSocial() + ": " + sucursales.size());
            return sucursales;
        } catch (Exception e) {
            throw new RuntimeException("Error obteniendo sucursales desde servicio SOAP: " + e.getMessage(), e);
        }
    }

    @Override
    public List<PlatoExterno> obtenerMenu() {
        try {
            List<PlatoExterno> platos = clienteParaOperacion("obtenerMenu")
                    .callServiceForList(PlatoExterno.class, "obtenerMenuResponse");

            System.out.println("Menu recibido de " + restaurante.getRazonSocial() + ": " + platos.size());
            return platos;
        } catch (Exception e) {
            throw new RuntimeException("Error obteniendo menus desde servicio SOAP: " + e.getMessage(), e);
        }
    }

    @Override
    public List<DisponibilidadExterna> consultarDisponibilidad(int nroSucursal, DisponibilidadCriteria criteria) {
        Map<String, Object> params = new HashMap<>();
        params.put("nroSucursal", nroSucursal);
        params.put("criteria", criteria);
        return clienteParaOperacion("consultarDisponibilidad")
                .callServiceForList(DisponibilidadExterna.class, "consultarDisponibilidadResponse", params);
    }

    @Override
    public ReservaExternaResponse registrarReserva(ReservaExternaRequest reserva) {
        Map<String, Object> params = new HashMap<>();
        params.put("reserva", reserva);
        return clienteParaOperacion("registrarReserva")
                .callServiceForObject(ReservaExternaResponse.class, "registrarReservaResponse", params);
    }

    @Override
    public ReservaExternaResponse cancelarReserva(String codReserva) {
        Map<String, Object> params = new HashMap<>();
        params.put("codReserva", codReserva);
        return clienteParaOperacion("cancelarReserva")
                .callServiceForObject(ReservaExternaResponse.class, "cancelarReservaResponse", params);

    }

    @Override
    public ReservaExternaResponse modificarReserva(String codReserva, ReservaExternaRequest reserva) {
        Map<String, Object> params = new HashMap<>();
        params.put("codReserva", codReserva);
        params.put("reserva", reserva);
        return clienteParaOperacion("modificarReserva")
                .callServiceForObject(ReservaExternaResponse.class, "modificarReservaResponse", params);
    }

    @Override
    public List<ContenidoExterno> obtenerContenidos() {
        try {
            List<ContenidoExterno> contenidos = clienteParaOperacion("obtenerContenidos")
                    .callServiceForList(ContenidoExterno.class, "obtenerContenidosResponse");

            System.out.println("Contenidos recibidos de " + restaurante.getRazonSocial() + ": " + contenidos.size());
            return contenidos;
        } catch (Exception e) {
            throw new RuntimeException("Error obteniendo contenidos desde servicio SOAP: " + e.getMessage(), e);
        }
    }

    @Override
    public ClickExternoResponse notificarClick(ClickExternoRequest click) {
        Map<String, Object> params = new HashMap<>();
        params.put("clic", click);
        return clienteParaOperacion("registrarClickContenido")
                .callServiceForObject(ClickExternoResponse.class, "registrarClickContenidoResponse", params);
    }

    @Override
    public PedidoExternoResponse registrarPedido(PedidoExternoRequest pedido) {
        Map<String, Object> params = new HashMap<>();
        params.put("pedido", pedido);
        return clienteParaOperacion("registrarPedido")
                .callServiceForObject(PedidoExternoResponse.class, "registrarPedidoResponse", params);
    }

    @Override
    public PedidoExternoResponse modificarPedido(String codPedido, PedidoExternoRequest pedido) {
        Map<String, Object> params = new HashMap<>();
        params.put("codPedido", codPedido);
        params.put("pedido", pedido);
        return clienteParaOperacion("modificarPedido")
                .callServiceForObject(PedidoExternoResponse.class, "modificarPedidoResponse", params);
    }

    @Override
    public PedidoExternoResponse cancelarPedido(String codPedido) {
        Map<String, Object> params = new HashMap<>();
        params.put("codPedido", codPedido);
        return clienteParaOperacion("cancelarPedido")
                .callServiceForObject(PedidoExternoResponse.class, "cancelarPedidoResponse", params);
    }

    @Override
    public ResenaExternaResponse registrarResena(ResenaExternaRequest resena) {
        Map<String, Object> params = new HashMap<>();
        params.put("resena", resena);
        return clienteParaOperacion("registrarResena")
                .callServiceForObject(ResenaExternaResponse.class, "registrarResenaResponse", params);
    }

    private SOAPClient clienteParaOperacion(String operacion) {
        return soapClientFactory.createSOAPClient(config, operacion);
    }
}
