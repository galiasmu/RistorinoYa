package ar.edu.ubp.das.ristorino.services.impl;

import ar.edu.ubp.das.ristorino.beans.Resena;
import ar.edu.ubp.das.ristorino.beans.ResenaPendiente;
import ar.edu.ubp.das.ristorino.beans.ResenaRequest;
import ar.edu.ubp.das.ristorino.beans.ResenaResponse;
import ar.edu.ubp.das.ristorino.beans.restaurante.ResenaExternaRequest;
import ar.edu.ubp.das.ristorino.beans.restaurante.ResenaExternaResponse;
import ar.edu.ubp.das.ristorino.repositories.ResenaRepository;
import ar.edu.ubp.das.ristorino.services.ResenaService;
import ar.edu.ubp.das.ristorino.services.RestauranteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static ar.edu.ubp.das.ristorino.utils.Constantes.*;

// Lógica de reseñas: la guarda en el portal y la informa al restaurante; si falla, la reenvía el batch
@Service
@Transactional
public class ResenaServiceImpl implements ResenaService {

    @Autowired
    private ResenaRepository resenaRepository;

    @Autowired
    private RestauranteService restauranteService;

    // 1) guarda la reseña en el portal, 2) la informa al restaurante.
    // Si el restaurante no responde, queda pendiente y la reenvía el batch, como los clics.
    @Override
    public ResenaResponse registrarResena(int nroCliente, ResenaRequest resena) {
        ResenaResponse respuesta = resenaRepository.insResena(nroCliente, resena);
        if (REGISTRADA.equals(respuesta.getEstado())) {
            notificarResenas(respuesta.getNroRestaurante());
        }
        return respuesta;
    }

    @Override
    public List<Resena> getResenas(int nroRestaurante) {
        return resenaRepository.getResenas(nroRestaurante);
    }

    // Igual que notificarClicks
    @Override
    public int notificarResenas(int nroRestaurante) {
        int notificadas = 0;
        for (ResenaPendiente pendiente : resenaRepository.getResenasPendientes(nroRestaurante)) {
            try {
                ResenaExternaResponse respuesta = restauranteService.obtenerFacade(nroRestaurante)
                        .registrarResena(transformarResena(pendiente));
                // Si el restaurante la rechaza (por ejemplo, porque ya estaba evaluada) igual se marca, para no reintentarla siempre
                resenaRepository.marcarResenaNotificada(pendiente.getNroResena());
                notificadas++;
                System.out.println("Reseña " + pendiente.getNroResena() + " notificada: " + respuesta.getEstado());
            } catch (Exception e) {
                // Queda pendiente y se reintenta en la próxima ejecución
                System.err.println("Error notificando la reseña " + pendiente.getNroResena() + ": " + e.getMessage());
            }
        }
        return notificadas;
    }

    private ResenaExternaRequest transformarResena(ResenaPendiente pendiente) {
        ResenaExternaRequest resena = new ResenaExternaRequest();
        resena.setCodReserva(pendiente.getCodReservaSucursal());
        resena.setCodPedido(pendiente.getCodPedidoSucursal());
        resena.setPuntaje(pendiente.getPuntaje());
        resena.setComentario(pendiente.getComentario());
        resena.setFechaHoraRegistro(pendiente.getFechaHoraRegistro());
        resena.setApellido(pendiente.getApellido());
        resena.setNombre(pendiente.getNombre());
        resena.setCorreo(pendiente.getCorreo());
        return resena;
    }
}
