package ar.edu.ubp.das.ristorino.resources;

import ar.edu.ubp.das.ristorino.beans.Recomendacion;
import ar.edu.ubp.das.ristorino.services.RecomendacionService;
import ar.edu.ubp.das.ristorino.utils.IdiomaUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Req 13, 36 y 49: requiere sesión (cae en /clientes/** de SecurityConfig); el cliente sale del token
@RestController
@RequestMapping("/clientes/me/recomendaciones")
public class RecomendacionResource {

    @Autowired
    private RecomendacionService recomendacionService;

    @GetMapping
    public ResponseEntity<List<Recomendacion>> getRecomendaciones(@AuthenticationPrincipal Jwt jwt,
                                                                  @RequestHeader(value = "Accept-Language", defaultValue = "es") String acceptLanguage) {
        List<Recomendacion> recomendaciones = recomendacionService.getRecomendaciones(Integer.parseInt(jwt.getSubject()), IdiomaUtils.codIdioma(acceptLanguage));
        return ResponseEntity.ok(recomendaciones);
    }

    @PostMapping
    public ResponseEntity<List<Recomendacion>> generarRecomendaciones(@AuthenticationPrincipal Jwt jwt,
                                                                      @RequestHeader(value = "Accept-Language", defaultValue = "es") String acceptLanguage) {
        List<Recomendacion> recomendaciones = recomendacionService.generarRecomendaciones(Integer.parseInt(jwt.getSubject()), IdiomaUtils.codIdioma(acceptLanguage));
        return ResponseEntity.ok(recomendaciones);
    }
}
