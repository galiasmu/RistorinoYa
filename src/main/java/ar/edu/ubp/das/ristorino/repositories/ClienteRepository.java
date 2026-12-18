package ar.edu.ubp.das.ristorino.repositories;

import ar.edu.ubp.das.ristorino.beans.Cliente;
import ar.edu.ubp.das.ristorino.beans.ClienteCriteria;
import ar.edu.ubp.das.ristorino.beans.PreferenciaCliente;
import ar.edu.ubp.das.ristorino.beans.RegistroRequest;
import ar.edu.ubp.das.ristorino.beans.RegistroResponse;
import ar.edu.ubp.das.ristorino.beans.ValorPreferencia;
import ar.edu.ubp.das.ristorino.components.SimpleJdbcCallFactory;
import com.google.gson.Gson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;

import java.util.List;

// Repository de clientes: SPs de registro, login, perfil, clave, preferencias y usuarios del admin
@Repository
public class ClienteRepository {

    @Autowired
    private SimpleJdbcCallFactory simpleJdbcCallFactory;

    private final Gson gson = new Gson();

    // claveHash: la contraseña ya hasheada con BCrypt
    public RegistroResponse insCliente(RegistroRequest registro, String claveHash) {
        String procedureName = "ins_cliente";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("apellido", registro.getApellido())
                .addValue("nombre", registro.getNombre())
                .addValue("clave", claveHash)
                .addValue("correo", registro.getCorreo())
                .addValue("telefonos", registro.getTelefonos())
                .addValue("nro_documento", registro.getNroDocumento())
                .addValue("direccion", registro.getDireccion())
                .addValue("nro_localidad", registro.getNroLocalidad())
                .addValue("preferencias", registro.getPreferencias() == null ? null : gson.toJson(registro.getPreferencias()));

        List<RegistroResponse> result = simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                RegistroResponse.class);

        return result.get(0);
    }

    public Cliente findByCorreo(String correo) {
        String procedureName = "get_cliente_por_correo";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("correo", correo);

        List<Cliente> result = simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                Cliente.class);

        return result.isEmpty() ? null : result.get(0);
    }

    public Cliente getCliente(int nroCliente) {
        String procedureName = "get_cliente";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_cliente", nroCliente);

        List<Cliente> result = simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                Cliente.class);

        return result.isEmpty() ? null : result.get(0);
    }

    public Cliente modificarPerfil(int nroCliente, Cliente cliente) {
        String procedureName = "upd_cliente";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_cliente", nroCliente)
                .addValue("apellido", cliente.getApellido())
                .addValue("nombre", cliente.getNombre())
                .addValue("telefonos", cliente.getTelefonos())
                .addValue("nro_localidad", cliente.getNroLocalidad());

        List<Cliente> result = simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                Cliente.class);

        return result.isEmpty() ? null : result.get(0);
    }

    public void modificarClave(int nroCliente, String claveHash) {
        String procedureName = "upd_clave_cliente";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_cliente", nroCliente)
                .addValue("clave", claveHash);

        simpleJdbcCallFactory.execute(procedureName, schemaName, params);
    }
    //repository de preferencias del cliente en comidas

    public List<PreferenciaCliente> getPreferenciasCliente(int nroCliente)  {

        String procedureName = "get_preferencias_clientes";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_cliente", nroCliente);

        List<PreferenciaCliente> result = simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                PreferenciaCliente.class);

        return result;
    }

    // Req 13: las preferencias del cliente con sus nombres ("Tipo de cocina: Peruana"), para la IA
    public List<ValorPreferencia> getPreferenciasConNombre(int nroCliente, String codIdioma) {
        String procedureName = "get_preferencias_cliente_nombres";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_cliente", nroCliente)
                .addValue("cod_idioma", codIdioma);

        return simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                ValorPreferencia.class);
    }

    public void modificarPreferencias(int nroCliente, List<PreferenciaCliente> preferencias) {
        String procedureName = "upd_preferencias_cliente";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_cliente", nroCliente)
                .addValue("preferencias", gson.toJson(preferencias));

        simpleJdbcCallFactory.execute(procedureName, schemaName, params);
    }

    // Req 23: usuarios registrados, con búsqueda por texto y estado
    public List<Cliente> getClientes(ClienteCriteria criteria) {
        String procedureName = "get_clientes";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("texto", criteria.getTexto())
                .addValue("habilitado", criteria.getHabilitado());

        return simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                Cliente.class);
    }

    // Req 24: el administrador cambia los datos, el estado y el rol de un usuario
    public Cliente modificarClienteAdmin(int nroCliente, Cliente cliente) {
        String procedureName = "upd_cliente_admin";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_cliente", nroCliente)
                .addValue("apellido", cliente.getApellido())
                .addValue("nombre", cliente.getNombre())
                .addValue("telefonos", cliente.getTelefonos())
                .addValue("habilitado", cliente.isHabilitado())
                .addValue("rol", cliente.getRol());

        List<Cliente> result = simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                Cliente.class);

        return result.isEmpty() ? null : result.get(0);
    }

}
