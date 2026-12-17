package ar.edu.ubp.das.ristorino.services;

import ar.edu.ubp.das.ristorino.beans.Resena;
import ar.edu.ubp.das.ristorino.beans.ResenaRequest;
import ar.edu.ubp.das.ristorino.beans.ResenaResponse;

import java.util.List;

// Interfaz del service de reseñas: registrar, listar y reenviar; la usan ResenaResource, RestauranteResource y el batch
public interface ResenaService {

    // Req 22: guarda la reseña y la informa al restaurante (Req 47)
    ResenaResponse registrarResena(int nroCliente, ResenaRequest resena);

    // Req 22: reseñas de la ficha del restaurante
    List<Resena> getResenas(int nroRestaurante);

    // Req 47: informa al restaurante las reseñas pendientes; devuelve cuántas informó
    int notificarResenas(int nroRestaurante);
}
