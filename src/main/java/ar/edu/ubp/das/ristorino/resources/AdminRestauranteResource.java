package ar.edu.ubp.das.ristorino.resources;

import ar.edu.ubp.das.ristorino.beans.RestauranteAdmin;
import ar.edu.ubp.das.ristorino.services.RestauranteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Endpoints /admin/restaurantes (Req 25 a 28): alta, baja y modificación de restaurantes
// Req 25 a 28. La sincronización con cada restaurante sigue en AdminTaskResource (misma ruta base)
@RestController
@RequestMapping("/admin/restaurantes")
public class AdminRestauranteResource {

    @Autowired
    private RestauranteService restauranteService;

    @GetMapping
    public ResponseEntity<List<RestauranteAdmin>> getRestaurantes() {
        List<RestauranteAdmin> restaurantes = restauranteService.getRestaurantesAdmin();
        return ResponseEntity.ok(restaurantes);
    }

    @PostMapping
    public ResponseEntity<RestauranteAdmin> insRestaurante(@RequestBody RestauranteAdmin restaurante) {
        restaurante.setNroRestaurante(restauranteService.insRestaurante(restaurante));
        restaurante.setHabilitado(true);
        return ResponseEntity.status(HttpStatus.CREATED).body(restaurante);
    }

    @PutMapping("/{nroRestaurante}")
    public ResponseEntity<Void> modificarRestaurante(@PathVariable int nroRestaurante, @RequestBody RestauranteAdmin restaurante) {
        restauranteService.modificarRestaurante(nroRestaurante, restaurante);
        return ResponseEntity.ok().build();
    }

    // Baja lógica: deja de mostrarse en el portal, pero sus reservas y clics siguen para la liquidación
    @DeleteMapping("/{nroRestaurante}")
    public ResponseEntity<Void> bajaRestaurante(@PathVariable int nroRestaurante) {
        restauranteService.bajaRestaurante(nroRestaurante);
        return ResponseEntity.noContent().build();
    }
}
