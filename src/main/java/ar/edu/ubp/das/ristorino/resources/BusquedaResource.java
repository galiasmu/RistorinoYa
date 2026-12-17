package ar.edu.ubp.das.ristorino.resources;

import ar.edu.ubp.das.ristorino.beans.BusquedaRequest;
import ar.edu.ubp.das.ristorino.beans.FiltrosBusqueda;
import ar.edu.ubp.das.ristorino.beans.ResultadoBusqueda;
import ar.edu.ubp.das.ristorino.services.BusquedaService;
import ar.edu.ubp.das.ristorino.utils.IdiomaUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Endpoints /busqueda: búsqueda por filtros y en lenguaje natural con IA
@RestController
@RequestMapping("/busqueda")
public class BusquedaResource {

    @Autowired
    private BusquedaService busquedaService;

    // Req 9: búsqueda con filtros (valores de preferencias y barrio)
    @PostMapping("/filtros")
    public ResponseEntity<List<ResultadoBusqueda>> buscar(@RequestBody FiltrosBusqueda filtros) {
        List<ResultadoBusqueda> resultados = busquedaService.buscar(filtros);
        return ResponseEntity.ok(resultados);
    }

    // Req 10: búsqueda en lenguaje natural (usa el motor de IA)
    @PostMapping("/lenguaje-natural")
    public ResponseEntity<?> buscarLenguajeNatural(@RequestHeader(value = "Accept-Language", defaultValue = "es") String acceptLanguage,
                                                   @RequestBody BusquedaRequest busqueda) {
        try {
            return ResponseEntity.ok(busquedaService.buscarLenguajeNatural(busqueda.getTexto(), IdiomaUtils.codIdioma(acceptLanguage)));
        } catch (UnsupportedOperationException e) {
            return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).body(e.getMessage());
        }
    }
}
