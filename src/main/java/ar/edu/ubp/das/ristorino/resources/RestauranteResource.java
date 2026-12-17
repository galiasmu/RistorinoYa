package ar.edu.ubp.das.ristorino.resources;

import ar.edu.ubp.das.ristorino.beans.DisponibilidadCriteria;
import ar.edu.ubp.das.ristorino.beans.Plato;
import ar.edu.ubp.das.ristorino.beans.Resena;
import ar.edu.ubp.das.ristorino.beans.Restaurante;
import ar.edu.ubp.das.ristorino.beans.Sucursal;
import ar.edu.ubp.das.ristorino.beans.restaurante.DisponibilidadExterna;
import ar.edu.ubp.das.ristorino.services.ResenaService;
import ar.edu.ubp.das.ristorino.services.RestauranteService;
import ar.edu.ubp.das.ristorino.utils.IdiomaUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Endpoints /restaurantes: lista, ficha, sucursales, menú, reseñas y disponibilidad
@RestController
@RequestMapping("/restaurantes")
public class RestauranteResource {

    @Autowired
    private RestauranteService restauranteService;

    @Autowired
    private ResenaService resenaService;

    @GetMapping
    public ResponseEntity<List<Restaurante>> getRestaurantes() {
        List<Restaurante> restaurantes = restauranteService.getRestaurantes();
        return ResponseEntity.ok(restaurantes);
    }

    @GetMapping("/{nroRestaurante}")
    public ResponseEntity<Restaurante> getRestaurante(@PathVariable int nroRestaurante) {
        Restaurante restaurante = restauranteService.getRestaurante(nroRestaurante);
        return restaurante == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(restaurante);
    }

    // Req 11: sucursales con zonas, turnos y preferencias
    @GetMapping("/{nroRestaurante}/sucursales")
    public ResponseEntity<List<Sucursal>> getSucursales(@RequestHeader(value = "Accept-Language", defaultValue = "es") String acceptLanguage,
                                                        @PathVariable int nroRestaurante) {
        List<Sucursal> sucursales = restauranteService.getSucursales(nroRestaurante, IdiomaUtils.codIdioma(acceptLanguage));
        return ResponseEntity.ok(sucursales);
    }

    @GetMapping("/{nroRestaurante}/menu")
    public ResponseEntity<List<Plato>> getPlato(@PathVariable int nroRestaurante) {
        List<Plato> platos = restauranteService.getPlatos(nroRestaurante);
        return ResponseEntity.ok(platos);
    }

    // Req 22: reseñas del restaurante, para la ficha (no requiere login)
    @GetMapping("/{nroRestaurante}/resenas")
    public ResponseEntity<List<Resena>> getResenas(@PathVariable int nroRestaurante) {
        List<Resena> resenas = resenaService.getResenas(nroRestaurante);
        return ResponseEntity.ok(resenas);
    }

    // Req 14/37: grilla de disponibilidad, consultada en tiempo real al restaurante (no requiere login)
    @PostMapping("/{nroRestaurante}/sucursales/{nroSucursal}/disponibilidad")
    public ResponseEntity<?> consultarDisponibilidad(@PathVariable int nroRestaurante,
                                                     @PathVariable int nroSucursal,
                                                     @RequestBody DisponibilidadCriteria criteria) {
        try {
            List<DisponibilidadExterna> disponibilidad =
                    restauranteService.consultarDisponibilidad(nroRestaurante, nroSucursal, criteria);
            return ResponseEntity.ok(disponibilidad);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("Error consultando al restaurante: " + e.getMessage());
        }
    }
}
