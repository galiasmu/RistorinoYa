package ar.edu.ubp.das.ristorino.resources;

import ar.edu.ubp.das.ristorino.services.ContenidoService;
import ar.edu.ubp.das.ristorino.services.RestauranteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Dispara a mano la sincronización con los restaurantes (lo mismo que hacen los ejecutores de batch/)
@RestController
@RequestMapping("/admin/restaurantes")
public class AdminTaskResource {

    @Autowired
    private RestauranteService restauranteService;

    @Autowired
    private ContenidoService contenidoService;

    // Req 45
    @PostMapping("/{nroRestaurante}/actualizar-sucursales")
    public ResponseEntity<String> actualizarSucursales(@PathVariable int nroRestaurante) {
        try {
            int guardadas = restauranteService.actualizarSucursales(nroRestaurante);
            return ResponseEntity.ok("Sucursales actualizadas para el restaurante " + nroRestaurante + ": " + guardadas);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/{nroRestaurante}/actualizar-menu")
    public ResponseEntity<String> actualizarMenu(@PathVariable int nroRestaurante) {
        try {
            int guardadas = restauranteService.actualizarMenu(nroRestaurante);
            return ResponseEntity.ok("menu actualizado para el restaurante " + nroRestaurante + ": " + guardadas);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }

    // Req 11: trae la descripción del restaurante (REST o SOAP) y la guarda en el portal
    @PostMapping("/{nroRestaurante}/actualizar-restaurante")
    public ResponseEntity<String> actualizarRestaurante(@PathVariable int nroRestaurante) {
        try {
            restauranteService.actualizarRestaurante(nroRestaurante);
            return ResponseEntity.ok("Restaurante actualizado: " + nroRestaurante);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }

    // Req 46
    @PostMapping("/{nroRestaurante}/actualizar-contenidos")
    public ResponseEntity<String> actualizarContenidos(@PathVariable int nroRestaurante) {
        try {
            int guardados = contenidoService.actualizarContenidos(nroRestaurante);
            return ResponseEntity.ok("Contenidos actualizados para el restaurante " + nroRestaurante + ": " + guardados);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }

    // Req 50
    @PostMapping("/{nroRestaurante}/notificar-clicks")
    public ResponseEntity<String> notificarClicks(@PathVariable int nroRestaurante) {
        try {
            int notificados = contenidoService.notificarClicks(nroRestaurante);
            return ResponseEntity.ok("Clics notificados al restaurante " + nroRestaurante + ": " + notificados);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }

    // Req 34/48
    @PostMapping("/generar-contenidos")
    public ResponseEntity<String> generarContenidos() {
        try {
            int generados = contenidoService.generarContenidosPromocionales();
            return ResponseEntity.ok("Contenidos generados: " + generados);
        } catch (UnsupportedOperationException e) {
            return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }
}
