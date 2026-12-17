package ar.edu.ubp.das.ristorino.resources;

import ar.edu.ubp.das.ristorino.beans.PedidoCliente;
import ar.edu.ubp.das.ristorino.beans.PedidoRequest;
import ar.edu.ubp.das.ristorino.beans.PedidoResponse;
import ar.edu.ubp.das.ristorino.beans.ReservaCriteria;
import ar.edu.ubp.das.ristorino.services.PedidoService;
import ar.edu.ubp.das.ristorino.utils.IdiomaUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static ar.edu.ubp.das.ristorino.utils.Constantes.*;

// Endpoints /pedidos: confirmar, listar, cancelar y modificar pedidos para retirar
// Igual que ReservaResource: todas las rutas requieren sesión iniciada y el nroCliente viaja en el "sub" del JWT
@RestController
@RequestMapping("/pedidos")
public class PedidoResource {

    @Autowired
    private PedidoService pedidoService;

    // Req 19: confirmar pedido → 201 CONFIRMADO | 409 RECHAZADO (con el motivo)
    @PostMapping
    public ResponseEntity<?> confirmarPedido(@AuthenticationPrincipal Jwt jwt,
                                             @RequestBody PedidoRequest pedido) {
        try {
            PedidoResponse respuesta = pedidoService.confirmarPedido(Integer.parseInt(jwt.getSubject()), pedido);
            return CONFIRMADO.equals(respuesta.getEstado())
                    ? ResponseEntity.status(HttpStatus.CREATED).body(respuesta)
                    : ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("Error registrando el pedido en el restaurante: " + e.getMessage());
        }
    }

    // Req 16: pedidos del cliente con los mismos filtros que las reservas
    @PostMapping("/cliente")
    public ResponseEntity<List<PedidoCliente>> getPedidos(@AuthenticationPrincipal Jwt jwt,
                                                          @RequestHeader(value = "Accept-Language", defaultValue = "es") String acceptLanguage,
                                                          @RequestBody ReservaCriteria criteria) {
        List<PedidoCliente> pedidos = pedidoService.getPedidosCliente(Integer.parseInt(jwt.getSubject()), IdiomaUtils.codIdioma(acceptLanguage), criteria);
        return ResponseEntity.ok(pedidos);
    }

    // Req 20
    @PutMapping("/{nroPedido}/cancelacion")
    public ResponseEntity<?> cancelarPedido(@AuthenticationPrincipal Jwt jwt,
                                            @PathVariable int nroPedido) {
        try {
            PedidoResponse respuesta = pedidoService.cancelarPedido(Integer.parseInt(jwt.getSubject()), nroPedido);
            return CANCELADO.equals(respuesta.getEstado())
                    ? ResponseEntity.ok(respuesta)
                    : ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("Error cancelando el pedido: " + e.getMessage());
        }
    }

    // Req 42
    @PutMapping("/{nroPedido}")
    public ResponseEntity<?> modificarPedido(@AuthenticationPrincipal Jwt jwt,
                                             @PathVariable int nroPedido,
                                             @RequestBody PedidoRequest pedido) {
        try {
            PedidoResponse respuesta = pedidoService.modificarPedido(Integer.parseInt(jwt.getSubject()), nroPedido, pedido);
            return MODIFICADO.equals(respuesta.getEstado())
                    ? ResponseEntity.ok(respuesta)
                    : ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("Error modificando el pedido: " + e.getMessage());
        }
    }
}
