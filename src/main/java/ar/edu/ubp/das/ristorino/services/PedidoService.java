package ar.edu.ubp.das.ristorino.services;

import ar.edu.ubp.das.ristorino.beans.PedidoCliente;
import ar.edu.ubp.das.ristorino.beans.PedidoRequest;
import ar.edu.ubp.das.ristorino.beans.PedidoResponse;
import ar.edu.ubp.das.ristorino.beans.ReservaCriteria;

import java.util.List;

// Interfaz del service de pedidos: confirmar, listar, cancelar y modificar; la usa PedidoResource
public interface PedidoService {

    // Req 19/41
    PedidoResponse confirmarPedido(int nroCliente, PedidoRequest pedido);

    // Req 16
    List<PedidoCliente> getPedidosCliente(int nroCliente, String codIdioma, ReservaCriteria criteria);

    // Req 20/43
    PedidoResponse cancelarPedido(int nroCliente, int nroPedido);

    // Req 42
    PedidoResponse modificarPedido(int nroCliente, int nroPedido, PedidoRequest pedido);
}
