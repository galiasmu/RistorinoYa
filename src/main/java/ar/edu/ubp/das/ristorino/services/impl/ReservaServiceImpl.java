package ar.edu.ubp.das.ristorino.services.impl;

import ar.edu.ubp.das.ristorino.beans.Cliente;
import ar.edu.ubp.das.ristorino.beans.Costo;
import ar.edu.ubp.das.ristorino.beans.ReservaCliente;
import ar.edu.ubp.das.ristorino.beans.ReservaCriteria;
import ar.edu.ubp.das.ristorino.beans.ReservaRequest;
import ar.edu.ubp.das.ristorino.beans.ReservaResponse;
import ar.edu.ubp.das.ristorino.beans.restaurante.ReservaExternaRequest;
import ar.edu.ubp.das.ristorino.beans.restaurante.ReservaExternaResponse;
import ar.edu.ubp.das.ristorino.repositories.ClienteRepository;
import ar.edu.ubp.das.ristorino.repositories.ReglaRepository;
import ar.edu.ubp.das.ristorino.repositories.ReservaRepository;
import ar.edu.ubp.das.ristorino.services.ReservaService;
import ar.edu.ubp.das.ristorino.services.RestauranteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static ar.edu.ubp.das.ristorino.utils.Constantes.*;

// Lógica de reservas: valida el máximo de comensales, la registra en el restaurante y la guarda con su fee
@Service
@Transactional
public class ReservaServiceImpl implements ReservaService {

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private RestauranteService restauranteService;

    @Autowired
    private ReglaRepository reglaRepository;

    // 1) calcula el fee vigente, 2) registra la reserva en el restaurante (tiempo real),
    // 3) si el restaurante la confirma, la guarda en el portal con su código y el fee
    @Override
    public ReservaResponse confirmarReserva(int nroCliente, ReservaRequest reserva) {
        if (superaMaxComensales(reserva)) {
            return rechazarPorComensales();
        }
        Cliente cliente = clienteRepository.getCliente(nroCliente);
        Costo costo = reservaRepository.getCostoVigente(COSTO_RESERVA);
        BigDecimal costoReserva = costo == null ? BigDecimal.ZERO : costo.getMonto();

        ReservaExternaResponse respuesta = restauranteService.obtenerFacade(reserva.getNroRestaurante())
                .registrarReserva(transformarReserva(reserva, cliente, costoReserva));

        ReservaResponse resultado = new ReservaResponse();
        resultado.setEstado(respuesta.getEstado());
        resultado.setMotivo(respuesta.getMotivo());
        resultado.setCodReservaSucursal(respuesta.getCodReserva());
        resultado.setNroRestaurante(reserva.getNroRestaurante());
        resultado.setNroSucursal(reserva.getNroSucursal());
        resultado.setCodZona(reserva.getCodZona());
        resultado.setFecha(reserva.getFecha());
        resultado.setHora(reserva.getHora());
        resultado.setCantAdultos(reserva.getCantAdultos());
        resultado.setCantMenores(reserva.getCantMenores());
        resultado.setCostoReserva(costoReserva);

        if (CONFIRMADA.equals(respuesta.getEstado())) {
            try {
                resultado.setNroReserva(reservaRepository.insReserva(nroCliente, reserva, costoReserva, respuesta.getCodReserva()));
            } catch (DataAccessException e) {
                // El restaurante ya la confirmó, pero el portal todavía no tiene esa zona o turno: se sincroniza y se guarda
                restauranteService.actualizarSucursales(reserva.getNroRestaurante());
                resultado.setNroReserva(reservaRepository.insReserva(nroCliente, reserva, costoReserva, respuesta.getCodReserva()));
            }
        }
        return resultado;
    }

    @Override
    public ReservaResponse cancelarReserva(int nroCliente, int nroReserva) {
        ReservaCliente reservaCliente = reservaRepository.getReservaCliente(nroCliente, nroReserva);

        ReservaExternaResponse respuesta = restauranteService.obtenerFacade(reservaCliente.getNroRestaurante())
                .cancelarReserva(reservaCliente.getCodReservaSucursal());

        ReservaResponse resultado = new ReservaResponse();
        resultado.setEstado(respuesta.getEstado());
        resultado.setMotivo(respuesta.getMotivo());
        resultado.setNroReserva(nroReserva);
        resultado.setCodReservaSucursal(reservaCliente.getCodReservaSucursal());

        if (CANCELADA.equals(respuesta.getEstado())) {
            reservaRepository.cancelarReserva(nroCliente, nroReserva);
        }
        return resultado;
    }

    @Override
    public ReservaResponse modificarReserva(int nroCliente, int nroReserva, ReservaRequest reserva) {
        if (superaMaxComensales(reserva)) {
            return rechazarPorComensales();
        }
        ReservaCliente reservaCliente = reservaRepository.getReservaCliente(nroCliente, nroReserva);

        ReservaExternaRequest externa = new ReservaExternaRequest();
        externa.setFecha(reserva.getFecha());
        externa.setHora(reserva.getHora());
        externa.setCantAdultos(reserva.getCantAdultos());
        externa.setCantMenores(reserva.getCantMenores());

        ReservaExternaResponse respuesta = restauranteService.obtenerFacade(reservaCliente.getNroRestaurante())
                .modificarReserva(reservaCliente.getCodReservaSucursal(), externa);

        ReservaResponse resultado = new ReservaResponse();
        resultado.setEstado(respuesta.getEstado());
        resultado.setMotivo(respuesta.getMotivo());
        resultado.setNroReserva(nroReserva);
        resultado.setCodReservaSucursal(reservaCliente.getCodReservaSucursal());

        if (MODIFICADA.equals(respuesta.getEstado())) {
            reservaRepository.modificarReserva(nroCliente, nroReserva, reserva);
        }
        return resultado;

    }

    @Override
    public List<ReservaCliente> getReservasCliente(int nroCliente, String codIdioma, ReservaCriteria criteria) {
        return reservaRepository.getReservasCliente(nroCliente, codIdioma, criteria);
    }

    // Req 30: regla del portal; si se pasa, ni se le pregunta al restaurante
    private boolean superaMaxComensales(ReservaRequest reserva) {
        int maximo = reglaRepository.getRegla(REGLA_MAX_COMENSALES).getValor();
        return reserva.getCantAdultos() + reserva.getCantMenores() > maximo;
    }

    private ReservaResponse rechazarPorComensales() {
        ReservaResponse resultado = new ReservaResponse();
        resultado.setEstado(RECHAZADA);
        resultado.setMotivo(REGLA_MAX_COMENSALES);
        return resultado;
    }

    private ReservaExternaRequest transformarReserva(ReservaRequest reserva, Cliente cliente, BigDecimal costoReserva) {
        ReservaExternaRequest externa = new ReservaExternaRequest();
        externa.setNroSucursal(reserva.getNroSucursal());
        externa.setCodZona(reserva.getCodZona());
        externa.setFecha(reserva.getFecha());
        externa.setHora(reserva.getHora());
        externa.setCantAdultos(reserva.getCantAdultos());
        externa.setCantMenores(reserva.getCantMenores());
        externa.setCostoReserva(costoReserva);
        externa.setApellido(cliente.getApellido());
        externa.setNombre(cliente.getNombre());
        externa.setCorreo(cliente.getCorreo());
        externa.setTelefonos(cliente.getTelefonos());
        return externa;
    }
}
