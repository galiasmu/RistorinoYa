package ar.edu.ubp.das.ristorino.resources;

import ar.edu.ubp.das.ristorino.beans.Regla;
import ar.edu.ubp.das.ristorino.services.ReglaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Req 30: reglas de funcionamiento del portal
@RestController
@RequestMapping("/admin/reglas")
public class ReglaResource {

    @Autowired
    private ReglaService reglaService;

    @GetMapping
    public ResponseEntity<List<Regla>> getReglas() {
        List<Regla> reglas = reglaService.getReglas();
        return ResponseEntity.ok(reglas);
    }

    @PutMapping
    public ResponseEntity<Void> modificarReglas(@RequestBody List<Regla> reglas) {
        reglaService.modificarReglas(reglas);
        return ResponseEntity.ok().build();
    }
}
