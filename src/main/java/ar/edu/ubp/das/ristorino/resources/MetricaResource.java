package ar.edu.ubp.das.ristorino.resources;

import ar.edu.ubp.das.ristorino.beans.MetricaCriteria;
import ar.edu.ubp.das.ristorino.beans.Metricas;
import ar.edu.ubp.das.ristorino.services.MetricaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Endpoint /admin/metricas (Req 29): métricas de uso del portal
// Req 29: las fechas van en el body (MetricaCriteria), como LiquidacionCriteria
@RestController
@RequestMapping("/admin/metricas")
public class MetricaResource {

    @Autowired
    private MetricaService metricaService;

    @PostMapping
    public ResponseEntity<Metricas> getMetricas(@RequestBody MetricaCriteria criteria) {
        Metricas metricas = metricaService.getMetricas(criteria);
        return ResponseEntity.ok(metricas);
    }
}
