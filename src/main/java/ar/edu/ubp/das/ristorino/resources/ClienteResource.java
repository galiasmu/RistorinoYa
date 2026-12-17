package ar.edu.ubp.das.ristorino.resources;

import ar.edu.ubp.das.ristorino.beans.CambioClaveRequest;
import ar.edu.ubp.das.ristorino.beans.Cliente;
import ar.edu.ubp.das.ristorino.beans.PreferenciaCliente;
import ar.edu.ubp.das.ristorino.services.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Endpoints /clientes/me: perfil, clave y preferencias del cliente logueado
@RestController
@RequestMapping("/clientes")
public class ClienteResource {

    @Autowired
    private AuthService authService;

    // Perfil del cliente logueado (requiere token): el nroCliente viaja en el "sub" del JWT
    @GetMapping("/me")
    public ResponseEntity<Cliente> getPerfil(@AuthenticationPrincipal Jwt jwt) {
        Cliente cliente = authService.getPerfil(Integer.parseInt(jwt.getSubject()));
        return ResponseEntity.ok(cliente);
    }

    // Req 7: modifica los datos personales del cliente logueado
    @PutMapping("/me")
    public ResponseEntity<Cliente> modificarPerfil(@AuthenticationPrincipal Jwt jwt, @RequestBody Cliente cliente) {
        Cliente modificado = authService.modificarPerfil(Integer.parseInt(jwt.getSubject()), cliente);
        return ResponseEntity.ok(modificado);
    }

    // Req 4: cambia la clave del cliente logueado (pide la actual)
    @PutMapping("/me/clave")
    public ResponseEntity<Void> modificarClave(@AuthenticationPrincipal Jwt jwt, @RequestBody CambioClaveRequest cambioClave) {
        boolean cambiada = authService.modificarClave(Integer.parseInt(jwt.getSubject()), cambioClave);
        return cambiada
                ? ResponseEntity.ok().build()
                : ResponseEntity.status(HttpStatus.CONFLICT).build();
    }

    //Editar preferencias clientes
    @GetMapping("/me/preferencias")
    public ResponseEntity<List<PreferenciaCliente>> preferenciaCliente(@AuthenticationPrincipal Jwt jwt) {
        List<PreferenciaCliente> preferenciaCliente = authService.getPreferenciasCliente(Integer.parseInt(jwt.getSubject()));
        return ResponseEntity.ok(preferenciaCliente);
    }

    @PutMapping("/me/preferencias")
    public ResponseEntity<Void> modificarPreferenciasClientes(@AuthenticationPrincipal Jwt jwt, @RequestBody List<PreferenciaCliente> preferencias) {
        authService.modificarPreferencias(Integer.parseInt(jwt.getSubject()), preferencias);
        return ResponseEntity.ok().build();
    }

}
