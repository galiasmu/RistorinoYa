package ar.edu.ubp.das.ristorino.services.impl;

import ar.edu.ubp.das.ristorino.beans.MetricaCriteria;
import ar.edu.ubp.das.ristorino.beans.MetricaRestaurante;
import ar.edu.ubp.das.ristorino.beans.Metricas;
import ar.edu.ubp.das.ristorino.repositories.MetricaRepository;
import ar.edu.ubp.das.ristorino.services.MetricaService;
import ar.edu.ubp.das.ristorino.services.RestauranteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Lógica de métricas: junta las de la base y mide cuánto tarda en contestar cada restaurante
@Service
@Transactional
public class MetricaServiceImpl implements MetricaService {

    @Autowired
    private MetricaRepository metricaRepository;

    @Autowired
    private RestauranteService restauranteService;

    @Override
    public Metricas getMetricas(MetricaCriteria criteria) {
        Metricas metricas = metricaRepository.getMetricas(criteria);
        List<MetricaRestaurante> restaurantes = metricaRepository.getMetricasRestaurantes(criteria);
        for (MetricaRestaurante restaurante : restaurantes) {
            medirServicio(restaurante);
        }
        metricas.setRestaurantes(restaurantes);
        return metricas;
    }

    // Rendimiento: cuánto tarda en contestar el servicio del restaurante (REST o SOAP, por la facade)
    private void medirServicio(MetricaRestaurante restaurante) {
        long inicio = System.currentTimeMillis();
        try {
            restauranteService.obtenerFacade(restaurante.getNroRestaurante()).obtenerRestaurante();
            restaurante.setTiempoRespuesta(System.currentTimeMillis() - inicio);
            restaurante.setEstadoServicio("OK");
        } catch (Exception e) {
            restaurante.setEstadoServicio("ERROR");
        }
    }
}
