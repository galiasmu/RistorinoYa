package ar.edu.ubp.das.ristorino.model;

import ar.edu.ubp.das.ristorino.beans.DisponibilidadCriteria;
import ar.edu.ubp.das.ristorino.beans.restaurante.*;

import java.util.List;

// Operaciones que el portal consume de cada restaurante, sin importar si el servicio es REST o SOAP.
// La facade solo se encarga de la comunicación: no accede a la BD del portal.
public interface RestauranteFacade {

    RestauranteExterno obtenerRestaurante();

    List<PlatoExterno> obtenerMenu();

    // Req 45: sucursales publicadas por el restaurante (el portal las guarda después)
    List<SucursalExterna> obtenerSucursales();

    // Req 37: disponibilidad en tiempo real (codZona null = todas las zonas)
    List<DisponibilidadExterna> consultarDisponibilidad(int nroSucursal, DisponibilidadCriteria criteria);

    // Req 38: registra la reserva en el sistema del restaurante
    ReservaExternaResponse registrarReserva(ReservaExternaRequest reserva);

    // Req 40: Cancelar reserva
    ReservaExternaResponse cancelarReserva(String codReserva);

    // Req 38: Modificar Reserva
    ReservaExternaResponse modificarReserva(String codReserva, ReservaExternaRequest reserva);

    // Req 46: contenidos que el restaurante quiere publicar (el portal los guarda después)
    List<ContenidoExterno> obtenerContenidos();

    // Req 50: informa un clic al restaurante
    ClickExternoResponse notificarClick(ClickExternoRequest click);

    // Req 41: registra el pedido para retirar en el sistema del restaurante
    PedidoExternoResponse registrarPedido(PedidoExternoRequest pedido);

    // Req 42: reemplaza los platos y el horario de retiro
    PedidoExternoResponse modificarPedido(String codPedido, PedidoExternoRequest pedido);

    // Req 43
    PedidoExternoResponse cancelarPedido(String codPedido);

    // Req 47: informa una reseña al restaurante
    ResenaExternaResponse registrarResena(ResenaExternaRequest resena);
}
