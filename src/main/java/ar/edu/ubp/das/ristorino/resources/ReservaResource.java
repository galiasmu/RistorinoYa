package ar.edu.ubp.das.ristorino.resources;

import ar.edu.ubp.das.ristorino.beans.ReservaCliente;
import ar.edu.ubp.das.ristorino.beans.ReservaCriteria;
import ar.edu.ubp.das.ristorino.beans.ReservaRequest;
import ar.edu.ubp.das.ristorino.beans.ReservaResponse;
import ar.edu.ubp.das.ristorino.services.ReservaService;
import ar.edu.ubp.das.ristorino.utils.IdiomaUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static ar.edu.ubp.das.ristorino.utils.Constantes.*;

// Endpoints /reservas: confirmar, listar, cancelar y modificar reservas
// Todas las rutas requieren sesión iniciada (SecurityConfig): el nroCliente viaja en el "sub" del JWT
@RestController
@RequestMapping("/reservas")
public class ReservaResource {

    @Autowired
    private ReservaService reservaService;

    // Req 15: confirmar reserva → 201 CONFIRMADA | 409 RECHAZADA (el front vuelve a pedir la disponibilidad)
    @PostMapping
    public ResponseEntity<?> confirmarReserva(@AuthenticationPrincipal Jwt jwt,
                                              @RequestBody ReservaRequest reserva) {
        try {
            ReservaResponse respuesta = reservaService.confirmarReserva(Integer.parseInt(jwt.getSubject()), reserva);
            return CONFIRMADA.equals(respuesta.getEstado())
                    ? ResponseEntity.status(HttpStatus.CREATED).body(respuesta)
                    : ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("Error registrando la reserva en el restaurante: " + e.getMessage());
        }
    }

    // Req 16: reservas del cliente con filtros por estado y fechas
    @PostMapping("/cliente")
    public ResponseEntity<List<ReservaCliente>> getReservas(@AuthenticationPrincipal Jwt jwt,
                                                            @RequestHeader(value = "Accept-Language", defaultValue = "es") String acceptLanguage,
                                                            @RequestBody ReservaCriteria criteria) {
        List<ReservaCliente> reservas = reservaService.getReservasCliente(Integer.parseInt(jwt.getSubject()), IdiomaUtils.codIdioma(acceptLanguage), criteria);
        return ResponseEntity.ok(reservas);
    }

    @PutMapping("/{nroReserva}/cancelacion")
    public ResponseEntity<?> cancelarReserva(@AuthenticationPrincipal Jwt jwt,
                                             @PathVariable int nroReserva) {
        try {
            ReservaResponse respuesta = reservaService.cancelarReserva(Integer.parseInt(jwt.getSubject()), nroReserva);
            return CANCELADA.equals(respuesta.getEstado())
                    ? ResponseEntity.ok(respuesta)
                    : ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);


        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("Error cancelando reserva: " + e.getMessage());
        }
    }
    @PutMapping("/{nroReserva}/modificacion")
    public ResponseEntity<?> modificarReserva(@AuthenticationPrincipal Jwt jwt,
                                             @PathVariable int nroReserva,
                                              @RequestBody ReservaRequest reserva) {
        try {
            ReservaResponse respuesta = reservaService.modificarReserva(Integer.parseInt(jwt.getSubject()), nroReserva, reserva);
            return MODIFICADA.equals(respuesta.getEstado())
                    ? ResponseEntity.ok(respuesta)
                    : ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);


        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("Error modificando reserva: " + e.getMessage());
        }
    }

}
