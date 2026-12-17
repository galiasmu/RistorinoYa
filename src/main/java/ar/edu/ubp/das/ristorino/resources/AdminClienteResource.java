package ar.edu.ubp.das.ristorino.resources;

import ar.edu.ubp.das.ristorino.beans.Cliente;
import ar.edu.ubp.das.ristorino.beans.ClienteCriteria;
import ar.edu.ubp.das.ristorino.services.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Endpoints /admin/clientes (Req 23 y 24): el admin busca y modifica usuarios
// Req 23 y 24: solo para el administrador (/admin/** en SecurityConfig)
@RestController
@RequestMapping("/admin/clientes")
public class AdminClienteResource {

    @Autowired
    private AuthService authService;

    @PostMapping("/busqueda")
    public ResponseEntity<List<Cliente>> getClientes(@RequestBody ClienteCriteria criteria) {
        List<Cliente> clientes = authService.getClientes(criteria);
        return ResponseEntity.ok(clientes);
    }

    @PutMapping("/{nroCliente}")
    public ResponseEntity<Cliente> modificarCliente(@PathVariable int nroCliente, @RequestBody Cliente cliente) {
        Cliente modificado = authService.modificarCliente(nroCliente, cliente);
        return modificado == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(modificado);
    }
}
