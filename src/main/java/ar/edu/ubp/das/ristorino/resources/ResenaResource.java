package ar.edu.ubp.das.ristorino.resources;

import ar.edu.ubp.das.ristorino.beans.ResenaRequest;
import ar.edu.ubp.das.ristorino.beans.ResenaResponse;
import ar.edu.ubp.das.ristorino.services.ResenaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import static ar.edu.ubp.das.ristorino.utils.Constantes.*;

// Endpoint /resenas: el cliente deja una reseña de una reserva o un pedido
// Requiere sesión iniciada (SecurityConfig). Las reseñas de la ficha están en RestauranteResource.
@RestController
@RequestMapping("/resenas")
public class ResenaResource {

    @Autowired
    private ResenaService resenaService;

    // Req 22: 201 REGISTRADA | 409 RECHAZADA (con el motivo)
    @PostMapping
    public ResponseEntity<ResenaResponse> registrarResena(@AuthenticationPrincipal Jwt jwt,
                                                          @RequestBody ResenaRequest resena) {
        ResenaResponse respuesta = resenaService.registrarResena(Integer.parseInt(jwt.getSubject()), resena);
        return REGISTRADA.equals(respuesta.getEstado())
                ? ResponseEntity.status(HttpStatus.CREATED).body(respuesta)
                : ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);
    }
}
