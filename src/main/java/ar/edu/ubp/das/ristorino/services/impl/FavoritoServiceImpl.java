package ar.edu.ubp.das.ristorino.services.impl;

import ar.edu.ubp.das.ristorino.beans.Restaurante;
import ar.edu.ubp.das.ristorino.repositories.FavoritoRepository;
import ar.edu.ubp.das.ristorino.services.FavoritoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Lógica de favoritos: pasa directo a FavoritoRepository
@Service
@Transactional
public class FavoritoServiceImpl implements FavoritoService {

    @Autowired
    private FavoritoRepository favoritoRepository;

    @Override
    public List<Restaurante> getFavoritos(int nroCliente) {
        return favoritoRepository.getFavoritos(nroCliente);
    }

    @Override
    public void agregarFavorito(int nroCliente, int nroRestaurante) {
        favoritoRepository.insFavorito(nroCliente, nroRestaurante);
    }

    @Override
    public void quitarFavorito(int nroCliente, int nroRestaurante) {
        favoritoRepository.delFavorito(nroCliente, nroRestaurante);
    }
}
