package ar.edu.ubp.das.ristorino.services.impl;

import ar.edu.ubp.das.ristorino.beans.Recomendacion;
import ar.edu.ubp.das.ristorino.beans.RecomendacionGenerada;
import ar.edu.ubp.das.ristorino.beans.Restaurante;
import ar.edu.ubp.das.ristorino.beans.ValorPreferencia;
import ar.edu.ubp.das.ristorino.model.ia.MotorIAFacade;
import ar.edu.ubp.das.ristorino.repositories.ClienteRepository;
import ar.edu.ubp.das.ristorino.repositories.RecomendacionRepository;
import ar.edu.ubp.das.ristorino.repositories.RestauranteRepository;
import ar.edu.ubp.das.ristorino.services.RecomendacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class RecomendacionServiceImpl implements RecomendacionService {

    @Autowired
    private RecomendacionRepository recomendacionRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private RestauranteRepository restauranteRepository;

    @Autowired
    private MotorIAFacade motorIAFacade;

    @Override
    public List<Recomendacion> getRecomendaciones(int nroCliente, String codIdioma) {
        return recomendacionRepository.getRecomendaciones(nroCliente, codIdioma);
    }

    @Override
    public List<Recomendacion> generarRecomendaciones(int nroCliente, String codIdioma) {
        List<ValorPreferencia> preferencias = clienteRepository.getPreferenciasConNombre(nroCliente, "es");
        List<Restaurante> restaurantes = restauranteRepository.getRestaurantes();
        List<RecomendacionGenerada> generadas = motorIAFacade.generarRecomendaciones(preferencias, restaurantes);

        // Solo se guardan restaurantes de la lista, una vez cada uno (la IA puede inventar o repetir un número)
        Set<Integer> disponibles = restaurantes.stream().map(Restaurante::getNroRestaurante).collect(Collectors.toSet());

        recomendacionRepository.delRecomendaciones(nroCliente);
        for (RecomendacionGenerada r : generadas) {
            if (!disponibles.remove(r.getNroRestaurante()) || r.getEs() == null || r.getEn() == null) {
                continue;
            }
            recomendacionRepository.insRecomendacion(nroCliente, r.getNroRestaurante(), "es", r.getEs());
            recomendacionRepository.insRecomendacion(nroCliente, r.getNroRestaurante(), "en", r.getEn());
        }
        return recomendacionRepository.getRecomendaciones(nroCliente, codIdioma);
    }
}
