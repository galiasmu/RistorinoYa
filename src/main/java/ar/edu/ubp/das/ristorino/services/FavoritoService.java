package ar.edu.ubp.das.ristorino.services;

import ar.edu.ubp.das.ristorino.beans.Restaurante;

import java.util.List;

public interface FavoritoService {

    // Req 21
    List<Restaurante> getFavoritos(int nroCliente);

    void agregarFavorito(int nroCliente, int nroRestaurante);

    void quitarFavorito(int nroCliente, int nroRestaurante);
}
