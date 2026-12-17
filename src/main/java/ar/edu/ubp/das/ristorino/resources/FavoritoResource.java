package ar.edu.ubp.das.ristorino.resources;

import ar.edu.ubp.das.ristorino.beans.Restaurante;
import ar.edu.ubp.das.ristorino.services.FavoritoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Endpoints /clientes/me/favoritos (Req 21): ver, agregar y quitar favoritos
// Req 21: requiere sesión (cae en /clientes/** de SecurityConfig); el cliente sale del token, nunca del body
@RestController
@RequestMapping("/clientes/me/favoritos")
public class FavoritoResource {

    @Autowired
    private FavoritoService favoritoService;

    @GetMapping
    public ResponseEntity<List<Restaurante>> getFavoritos(@AuthenticationPrincipal Jwt jwt) {
        List<Restaurante> favoritos = favoritoService.getFavoritos(Integer.parseInt(jwt.getSubject()));
        return ResponseEntity.ok(favoritos);
    }

    @PostMapping("/{nroRestaurante}")
    public ResponseEntity<Void> agregarFavorito(@AuthenticationPrincipal Jwt jwt, @PathVariable int nroRestaurante) {
        favoritoService.agregarFavorito(Integer.parseInt(jwt.getSubject()), nroRestaurante);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{nroRestaurante}")
    public ResponseEntity<Void> quitarFavorito(@AuthenticationPrincipal Jwt jwt, @PathVariable int nroRestaurante) {
        favoritoService.quitarFavorito(Integer.parseInt(jwt.getSubject()), nroRestaurante);
        return ResponseEntity.noContent().build();
    }
}
