package ar.edu.ubp.das.ristorino.resources;

import ar.edu.ubp.das.ristorino.beans.Cliente;
import ar.edu.ubp.das.ristorino.services.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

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
}
