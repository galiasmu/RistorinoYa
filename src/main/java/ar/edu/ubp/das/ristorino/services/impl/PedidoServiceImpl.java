package ar.edu.ubp.das.ristorino.services.impl;

import ar.edu.ubp.das.ristorino.beans.Cliente;
import ar.edu.ubp.das.ristorino.beans.ItemPedido;
import ar.edu.ubp.das.ristorino.beans.PedidoCliente;
import ar.edu.ubp.das.ristorino.beans.PedidoRequest;
import ar.edu.ubp.das.ristorino.beans.PedidoResponse;
import ar.edu.ubp.das.ristorino.beans.ReservaCriteria;
import ar.edu.ubp.das.ristorino.beans.restaurante.ItemPedidoExterno;
import ar.edu.ubp.das.ristorino.beans.restaurante.PedidoExternoRequest;
import ar.edu.ubp.das.ristorino.beans.restaurante.PedidoExternoResponse;
import ar.edu.ubp.das.ristorino.repositories.ClienteRepository;
import ar.edu.ubp.das.ristorino.repositories.PedidoRepository;
import ar.edu.ubp.das.ristorino.services.PedidoService;
import ar.edu.ubp.das.ristorino.services.RestauranteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static ar.edu.ubp.das.ristorino.utils.Constantes.*;

// Lógica de pedidos: primero lo registra en el restaurante y, si lo confirma, lo guarda en el portal
@Service
@Transactional
public class PedidoServiceImpl implements PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private RestauranteService restauranteService;

    // Igual que confirmarReserva: 1) registra el pedido en el restaurante (tiempo real),
    // 2) si el restaurante lo confirma, lo guarda en el portal con su código y el importe que calculó
    @Override
    public PedidoResponse confirmarPedido(int nroCliente, PedidoRequest pedido) {
        Cliente cliente = clienteRepository.getCliente(nroCliente);

        PedidoExternoRequest externo = transformarPedido(pedido);
        externo.setNroSucursal(pedido.getNroSucursal());
        externo.setApellido(cliente.getApellido());
        externo.setNombre(cliente.getNombre());
        externo.setCorreo(cliente.getCorreo());
        externo.setTelefonos(cliente.getTelefonos());

        PedidoExternoResponse respuesta = restauranteService.obtenerFacade(pedido.getNroRestaurante())
                .registrarPedido(externo);

        PedidoResponse resultado = new PedidoResponse();
        resultado.setEstado(respuesta.getEstado());
        resultado.setMotivo(respuesta.getMotivo());
        resultado.setCodPedidoSucursal(respuesta.getCodPedido());
        resultado.setNroRestaurante(pedido.getNroRestaurante());
        resultado.setNroSucursal(pedido.getNroSucursal());
        resultado.setFechaRetiro(pedido.getFechaRetiro());
        resultado.setHoraRetiro(pedido.getHoraRetiro());
        resultado.setImporteTotal(respuesta.getImporteTotal());

        if (CONFIRMADO.equals(respuesta.getEstado())) {
            resultado.setNroPedido(pedidoRepository.insPedido(nroCliente, pedido, respuesta.getImporteTotal(), respuesta.getCodPedido()));
        }
        return resultado;
    }

    @Override
    public PedidoResponse cancelarPedido(int nroCliente, int nroPedido) {
        PedidoCliente pedidoCliente = pedidoRepository.getPedidoCliente(nroCliente, nroPedido);

        PedidoExternoResponse respuesta = restauranteService.obtenerFacade(pedidoCliente.getNroRestaurante())
                .cancelarPedido(pedidoCliente.getCodPedidoSucursal());

        PedidoResponse resultado = new PedidoResponse();
        resultado.setEstado(respuesta.getEstado());
        resultado.setMotivo(respuesta.getMotivo());
        resultado.setNroPedido(nroPedido);
        resultado.setCodPedidoSucursal(pedidoCliente.getCodPedidoSucursal());

        if (CANCELADO.equals(respuesta.getEstado())) {
            pedidoRepository.cancelarPedido(nroCliente, nroPedido);
        }
        return resultado;
    }

    // Se manda el pedido completo: el restaurante reemplaza los platos y recalcula el importe
    @Override
    public PedidoResponse modificarPedido(int nroCliente, int nroPedido, PedidoRequest pedido) {
        PedidoCliente pedidoCliente = pedidoRepository.getPedidoCliente(nroCliente, nroPedido);

        PedidoExternoResponse respuesta = restauranteService.obtenerFacade(pedidoCliente.getNroRestaurante())
                .modificarPedido(pedidoCliente.getCodPedidoSucursal(), transformarPedido(pedido));

        PedidoResponse resultado = new PedidoResponse();
        resultado.setEstado(respuesta.getEstado());
        resultado.setMotivo(respuesta.getMotivo());
        resultado.setNroPedido(nroPedido);
        resultado.setCodPedidoSucursal(pedidoCliente.getCodPedidoSucursal());
        resultado.setImporteTotal(respuesta.getImporteTotal());

        if (MODIFICADO.equals(respuesta.getEstado())) {
            pedidoRepository.modificarPedido(nroCliente, nroPedido, pedido, respuesta.getImporteTotal());
        }
        return resultado;
    }

    @Override
    public List<PedidoCliente> getPedidosCliente(int nroCliente, String codIdioma, ReservaCriteria criteria) {
        return pedidoRepository.getPedidosCliente(nroCliente, codIdioma, criteria);
    }

    // Fecha, hora y platos con los nombres del contrato del restaurante
    private PedidoExternoRequest transformarPedido(PedidoRequest pedido) {
        List<ItemPedidoExterno> items = new ArrayList<>();
        for (ItemPedido item : pedido.getItems()) {
            ItemPedidoExterno externo = new ItemPedidoExterno();
            externo.setNroPlato(item.getNroPlato());
            externo.setCantidad(item.getCantidad());
            externo.setObservaciones(item.getObservaciones());
            items.add(externo);
        }
        PedidoExternoRequest externo = new PedidoExternoRequest();
        externo.setFechaRetiro(pedido.getFechaRetiro());
        externo.setHoraRetiro(pedido.getHoraRetiro());
        externo.setItems(items);
        return externo;
    }
}
