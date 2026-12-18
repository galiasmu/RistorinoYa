package ar.edu.ubp.das.ristorino.services;

import ar.edu.ubp.das.ristorino.beans.*;

import java.util.List;

// Interfaz del service de clientes: registro, login, perfil, clave y usuarios; la usan AuthResource, ClienteResource y AdminClienteResource
public interface AuthService {

    // Req 1
    RegistroResponse registrar(RegistroRequest registro);

    // Req 2: devuelve null si las credenciales no son válidas
    LoginResponse login(LoginRequest login);

    // Req 5
    void logout(String token);

    Cliente getPerfil(int nroCliente);

    //Modificar Cliente
    Cliente modificarPerfil(int nroCliente, Cliente cliente);

    //Cambiar clave cliente

    boolean modificarClave(int nroCliente, CambioClaveRequest cambioClave);

    // Req 3
    boolean recuperarClave(RecuperarClaveRequest recuperacion);

    //Preferencias de los clientes
    List<PreferenciaCliente> getPreferenciasCliente(int nroCliente);
    void modificarPreferencias(int nroCliente, List<PreferenciaCliente> preferencias);

    // Administración de usuarios (Req 23 y 24)
    List<Cliente> getClientes(ClienteCriteria criteria);

    Cliente modificarCliente(int nroCliente, Cliente cliente);

}
