package ar.edu.ubp.das.ristorino.services.impl;

import ar.edu.ubp.das.ristorino.beans.ClickPendiente;
import ar.edu.ubp.das.ristorino.beans.ClickRequest;
import ar.edu.ubp.das.ristorino.beans.Contenido;
import ar.edu.ubp.das.ristorino.beans.ContenidoAdmin;
import ar.edu.ubp.das.ristorino.beans.ContenidoCriteria;
import ar.edu.ubp.das.ristorino.beans.Costo;
import ar.edu.ubp.das.ristorino.beans.ContenidoSinGenerar;
import ar.edu.ubp.das.ristorino.beans.restaurante.ClickExternoRequest;
import ar.edu.ubp.das.ristorino.beans.restaurante.ClickExternoResponse;
import ar.edu.ubp.das.ristorino.beans.restaurante.ContenidoExterno;
import ar.edu.ubp.das.ristorino.beans.restaurante.RestauranteExterno;
import ar.edu.ubp.das.ristorino.model.RestauranteFacade;
import ar.edu.ubp.das.ristorino.model.ia.MotorIAFacade;
import ar.edu.ubp.das.ristorino.repositories.ContenidoRepository;
import ar.edu.ubp.das.ristorino.repositories.ReglaRepository;
import ar.edu.ubp.das.ristorino.repositories.ReservaRepository;
import ar.edu.ubp.das.ristorino.services.ContenidoService;
import ar.edu.ubp.das.ristorino.services.RestauranteService;
import ar.edu.ubp.das.ristorino.beans.ContenidoGenerado;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static ar.edu.ubp.das.ristorino.utils.Constantes.*;

// Lógica de las promos: las trae del restaurante, registra y avisa los clics y genera los textos con IA
@Service
@Transactional
public class ContenidoServiceImpl implements ContenidoService {

    @Autowired
    private ContenidoRepository contenidoRepository;

    @Autowired
    private RestauranteService restauranteService;

    @Autowired
    private MotorIAFacade motorIAFacade;

    @Autowired
    private ReglaRepository reglaRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    @Override
    public List<Contenido> getContenidosVigentes(String codIdioma, Integer nroRestaurante) {
        return contenidoRepository.getContenidosVigentes(codIdioma, nroRestaurante);
    }

    @Override
    public Integer registrarClick(ClickRequest click, Integer nroCliente) {
        // El fee del clic es el vigente en la tabla costos, igual que el de la reserva (Req 31)
        Costo costo = reservaRepository.getCostoVigente(COSTO_CLICK);
        return contenidoRepository.insClick(click.getNroRestaurante(), click.getNroIdioma(), click.getNroContenido(), nroCliente,
                costo == null ? null : costo.getMonto());
    }

    @Override
    public int actualizarContenidos(int nroRestaurante) {
        // Primero las sucursales: el restaurante entrega cada contenido una sola vez y algunos son de una sucursal
        restauranteService.actualizarSucursales(nroRestaurante);
        int diasVigencia = reglaRepository.getRegla(REGLA_DIAS_VIGENCIA_PROMOS).getValor();
        int guardados = 0;
        for (ContenidoExterno contenido : restauranteService.obtenerFacade(nroRestaurante).obtenerContenidos()) {
            try {
                contenidoRepository.insUpdContenido(nroRestaurante, contenido, diasVigencia);
                guardados++;
            } catch (Exception e) {
                System.err.println("Error al guardar el contenido " + contenido.getNroContenido() + ": " + e.getMessage());
            }
        }
        return guardados;
    }

    @Override
    public int notificarClicks(int nroRestaurante) {
        List<ClickPendiente> pendientes = contenidoRepository.getClicksPendientes(nroRestaurante);
        if (pendientes.isEmpty()) {
            return 0;
        }

        RestauranteFacade facade = restauranteService.obtenerFacade(nroRestaurante);
        int notificados = 0;
        for (ClickPendiente pendiente : pendientes) {
            try {
                ClickExternoResponse respuesta = facade.notificarClick(transformarClick(pendiente));
                // Si el restaurante lo rechaza (contenido inexistente) igual se marca, para no reintentarlo siempre
                contenidoRepository.marcarClickNotificado(pendiente);
                notificados++;
                System.out.println("Clic " + pendiente.getNroClick() + " notificado: " + respuesta.getEstado());
            } catch (Exception e) {
                // Queda pendiente y se reintenta en la próxima ejecución
                System.err.println("Error notificando el clic " + pendiente.getNroClick() + ": " + e.getMessage());
            }
        }
        return notificados;
    }

    @Override
    public int generarContenidosPromocionales() {
        int generados = 0;
        for (ContenidoSinGenerar contenido : contenidoRepository.getContenidosSinGenerar()) {
            RestauranteExterno identidad = restauranteService.obtenerFacade(contenido.getNroRestaurante()).obtenerRestaurante();
            ContenidoGenerado generado = motorIAFacade.generarContenidoPromocional(contenido, identidad);
            contenidoRepository.insUpdContenidoPromocional(contenido, "es", generado.getEs());
            contenidoRepository.insUpdContenidoPromocional(contenido, "en", generado.getEn());
            generados++;
        }
        return generados;
    }

    @Override
    public List<ContenidoAdmin> getContenidosGenerados(ContenidoCriteria criteria) {
        return contenidoRepository.getContenidosGenerados(criteria);
    }

    @Override
    public void eliminarContenidoGenerado(int nroRestaurante, int nroContenido) {
        contenidoRepository.eliminarContenidoGenerado(nroRestaurante, nroContenido);
    }

    private ClickExternoRequest transformarClick(ClickPendiente pendiente) {
        ClickExternoRequest click = new ClickExternoRequest();
        click.setNroContenido(Integer.parseInt(pendiente.getCodContenidoRestaurante()));
        click.setFechaHoraRegistro(pendiente.getFechaHoraRegistro());
        click.setCostoClick(pendiente.getCostoClick());
        click.setApellido(pendiente.getApellido());
        click.setNombre(pendiente.getNombre());
        click.setCorreo(pendiente.getCorreo());
        click.setTelefonos(pendiente.getTelefonos());
        return click;
    }
}
