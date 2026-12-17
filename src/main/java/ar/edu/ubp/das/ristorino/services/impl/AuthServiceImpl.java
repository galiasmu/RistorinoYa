package ar.edu.ubp.das.ristorino.services.impl;

import ar.edu.ubp.das.ristorino.beans.*;
import ar.edu.ubp.das.ristorino.components.JwtTokenProvider;
import ar.edu.ubp.das.ristorino.repositories.ClienteRepository;
import ar.edu.ubp.das.ristorino.services.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Lógica de clientes: hashea la clave (BCrypt), arma el token del login y llama a ClienteRepository
@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public RegistroResponse registrar(RegistroRequest registro) {
        if (registro.getClave() == null || !registro.getClave().equals(registro.getConfirmacionClave())) {
            RegistroResponse respuesta = new RegistroResponse();
            respuesta.setEstado("RECHAZADO");
            respuesta.setMotivo("CLAVES_NO_COINCIDEN");
            return respuesta;
        }
        // La contraseña se guarda hasheada (BCrypt), nunca en texto plano
        return clienteRepository.insCliente(registro, passwordEncoder.encode(registro.getClave()));
    }

    @Override
    public LoginResponse login(LoginRequest login) {
        Cliente cliente = clienteRepository.findByCorreo(login.getCorreo());
        if (cliente == null || !cliente.isHabilitado() || !passwordEncoder.matches(login.getClave(), cliente.getClave())) {
            return null;
        }

        LoginResponse respuesta = new LoginResponse();
        respuesta.setToken(jwtTokenProvider.generarToken(cliente.getNroCliente(), cliente.getCorreo(), cliente.getRol()));
        respuesta.setNroCliente(cliente.getNroCliente());
        respuesta.setApellido(cliente.getApellido());
        respuesta.setNombre(cliente.getNombre());
        respuesta.setCorreo(cliente.getCorreo());
        respuesta.setRol(cliente.getRol());
        return respuesta;
    }

    @Override
    public void logout(String token) {
        jwtTokenProvider.revocarToken(token);
    }

    @Override
    public Cliente getPerfil(int nroCliente) {
        return clienteRepository.getCliente(nroCliente);
    }

    @Override
    public Cliente modificarPerfil(int nroCliente, Cliente cliente) {return clienteRepository.modificarPerfil(nroCliente, cliente);}

    @Override
    public boolean modificarClave(int nroCliente, CambioClaveRequest cambioClave) {
        String correo = clienteRepository.getCliente(nroCliente).getCorreo();
        Cliente cliente = clienteRepository.findByCorreo(correo);

        if (!passwordEncoder.matches(cambioClave.getClaveActual(), cliente.getClave())) {
            return false;
        }
        clienteRepository.modificarClave(nroCliente, passwordEncoder.encode(cambioClave.getClaveNueva()));

        return true;

    }

    // Req 3: sin mail, el cliente demuestra quién es con el correo y el teléfono que registró
    @Override
    public boolean recuperarClave(RecuperarClaveRequest recuperacion) {
        Cliente cliente = clienteRepository.findByCorreo(recuperacion.getCorreo());
        if (cliente == null || !recuperacion.getTelefonos().equals(cliente.getTelefonos())) {
            return false;
        }
        clienteRepository.modificarClave(cliente.getNroCliente(), passwordEncoder.encode(recuperacion.getClaveNueva()));
        return true;
    }

    //Preferencias de los clientes
    @Override
    public List<PreferenciaCliente> getPreferenciasCliente(int nroCliente) {
        return clienteRepository.getPreferenciasCliente(nroCliente);
    }

    @Override
    public void modificarPreferencias(int nroCliente, List<PreferenciaCliente> preferencias) {
        clienteRepository.modificarPreferencias(nroCliente, preferencias);
    }

    // Req 23
    @Override
    public List<Cliente> getClientes(ClienteCriteria criteria) {
        return clienteRepository.getClientes(criteria);
    }

    // Req 24
    @Override
    public Cliente modificarCliente(int nroCliente, Cliente cliente) {
        return clienteRepository.modificarClienteAdmin(nroCliente, cliente);
    }



}
