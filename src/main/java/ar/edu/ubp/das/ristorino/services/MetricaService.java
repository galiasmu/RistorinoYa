package ar.edu.ubp.das.ristorino.services;

import ar.edu.ubp.das.ristorino.beans.MetricaCriteria;
import ar.edu.ubp.das.ristorino.beans.Metricas;

// Interfaz del service de métricas: métricas del admin; la usa MetricaResource
public interface MetricaService {

    // Req 29: uso del portal y tiempo de respuesta del servicio de cada restaurante
    Metricas getMetricas(MetricaCriteria criteria);
}
