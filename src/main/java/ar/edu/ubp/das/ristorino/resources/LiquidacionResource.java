package ar.edu.ubp.das.ristorino.resources;

import ar.edu.ubp.das.ristorino.beans.Liquidacion;
import ar.edu.ubp.das.ristorino.beans.LiquidacionCriteria;
import ar.edu.ubp.das.ristorino.services.LiquidacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Endpoint /admin/liquidaciones: liquidación mensual de fees por restaurante
@RestController
@RequestMapping("/admin/liquidaciones")
public class LiquidacionResource {

    @Autowired
    private LiquidacionService liquidacionService;

    @PostMapping
    public ResponseEntity<List<Liquidacion>> getLiquidacionMensual(@RequestBody LiquidacionCriteria criteria) {
        List<Liquidacion> liquidaciones = liquidacionService.getLiquidacionMensual(criteria);
        return ResponseEntity.ok(liquidaciones);
    }

}
