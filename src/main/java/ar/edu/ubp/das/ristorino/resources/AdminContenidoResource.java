package ar.edu.ubp.das.ristorino.resources;

import ar.edu.ubp.das.ristorino.beans.ContenidoAdmin;
import ar.edu.ubp.das.ristorino.beans.ContenidoCriteria;
import ar.edu.ubp.das.ristorino.services.ContenidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Endpoints /admin/contenidos (Req 32 y 33): el admin ve y borra los textos que generó la IA
// Req 32 y 33: textos que generó la IA
@RestController
@RequestMapping("/admin/contenidos")
public class AdminContenidoResource {

    @Autowired
    private ContenidoService contenidoService;

    @PostMapping("/busqueda")
    public ResponseEntity<List<ContenidoAdmin>> getContenidosGenerados(@RequestBody ContenidoCriteria criteria) {
        List<ContenidoAdmin> contenidos = contenidoService.getContenidosGenerados(criteria);
        return ResponseEntity.ok(contenidos);
    }

    @DeleteMapping("/{nroRestaurante}/{nroContenido}")
    public ResponseEntity<Void> eliminarContenidoGenerado(@PathVariable int nroRestaurante, @PathVariable int nroContenido) {
        contenidoService.eliminarContenidoGenerado(nroRestaurante, nroContenido);
        return ResponseEntity.noContent().build();
    }
}
