package ar.edu.ubp.das.ristorino.resources;

import ar.edu.ubp.das.ristorino.beans.Costo;
import ar.edu.ubp.das.ristorino.services.LiquidacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Req 31: tasas (fees) por reserva y por clic, con su vigencia. Las usa get_costo_vigente
@RestController
@RequestMapping("/admin/costos")
public class CostoResource {

    @Autowired
    private LiquidacionService liquidacionService;

    @GetMapping
    public ResponseEntity<List<Costo>> getCostos() {
        List<Costo> costos = liquidacionService.getCostos();
        return ResponseEntity.ok(costos);
    }

    @PostMapping
    public ResponseEntity<Void> insCosto(@RequestBody Costo costo) {
        liquidacionService.insCosto(costo);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
