package ar.edu.ubp.das.ristorino.resources;

import ar.edu.ubp.das.ristorino.beans.Barrio;
import ar.edu.ubp.das.ristorino.beans.EstadoReserva;
import ar.edu.ubp.das.ristorino.beans.Localidad;
import ar.edu.ubp.das.ristorino.beans.ValorPreferencia;
import ar.edu.ubp.das.ristorino.services.CatalogoService;
import ar.edu.ubp.das.ristorino.utils.IdiomaUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Endpoints /catalogo: datos de los combos (preferencias, localidades, barrios y estados)
@RestController
@RequestMapping("/catalogo")
public class CatalogoResource {

    @Autowired
    private CatalogoService catalogoService;

    // Valores de preferencias gastronómicas (registro y filtros de búsqueda)
    @GetMapping("/preferencias")
    public ResponseEntity<List<ValorPreferencia>> getPreferencias(@RequestHeader(value = "Accept-Language", defaultValue = "es") String acceptLanguage) {
        List<ValorPreferencia> preferencias = catalogoService.getPreferencias(IdiomaUtils.codIdioma(acceptLanguage));
        return ResponseEntity.ok(preferencias);
    }

    @GetMapping("/localidades")
    public ResponseEntity<List<Localidad>> getLocalidades() {
        List<Localidad> localidades = catalogoService.getLocalidades();
        return ResponseEntity.ok(localidades);
    }

    // Req 9: los barrios para el filtro de búsqueda
    @GetMapping("/barrios")
    public ResponseEntity<List<Barrio>> getBarrios() {
        List<Barrio> barrios = catalogoService.getBarrios();
        return ResponseEntity.ok(barrios);
    }

    @GetMapping("/estados-reservas")
    public ResponseEntity<List<EstadoReserva>> getEstadosReservas(@RequestHeader(value = "Accept-Language", defaultValue = "es") String acceptLanguage) {
        List<EstadoReserva> estados = catalogoService.getEstadosReservas(IdiomaUtils.codIdioma(acceptLanguage));
        return ResponseEntity.ok(estados);
    }
}
