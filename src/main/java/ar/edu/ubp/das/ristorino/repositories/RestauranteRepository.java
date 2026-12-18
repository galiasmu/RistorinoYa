package ar.edu.ubp.das.ristorino.repositories;

import ar.edu.ubp.das.ristorino.beans.*;
import ar.edu.ubp.das.ristorino.beans.restaurante.PlatoExterno;
import ar.edu.ubp.das.ristorino.beans.restaurante.SucursalExterna;
import ar.edu.ubp.das.ristorino.components.SimpleJdbcCallFactory;
import com.google.gson.Gson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;

import java.sql.Types;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// Repository de restaurantes: SPs de lista, ficha, sucursales, menú, búsqueda, configuración y admin
@Repository
public class RestauranteRepository {

    @Autowired
    private SimpleJdbcCallFactory simpleJdbcCallFactory;

    private final Gson gson = new Gson();

    public List<Restaurante> getRestaurantes() {
        String procedureName = "get_restaurantes";
        String schemaName = "dbo";

        return simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                "resultSet",
                Restaurante.class);
    }

    public Restaurante getRestaurante(int nroRestaurante) {
        String procedureName = "get_restaurante";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_restaurante", nroRestaurante);

        List<Restaurante> result = simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                Restaurante.class);

        return result.isEmpty() ? null : result.get(0);
    }

    public Optional<RestauranteConfig> findRestauranteConfig(int nroRestaurante) {
        String procedureName = "get_configuracion_restaurante";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_restaurante", nroRestaurante);

        List<RestauranteConfig> result = simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                RestauranteConfig.class);

        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }

    public List<Sucursal> getSucursales(int nroRestaurante, String codIdioma) {
        String procedureName = "get_sucursales_restaurante";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_restaurante", nroRestaurante)
                .addValue("cod_idioma", codIdioma);

        return simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                Sucursal.class);
    }

    // Req 44: el menú de un restaurante, para la ficha
    public List<Plato> getPlatos(int nroRestaurante) {
        String procedureName = "get_platos_restaurante";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_restaurante", nroRestaurante);

        return simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                Plato.class);
    }

    public List<ResultadoBusqueda> buscarRestaurantes(FiltrosBusqueda filtros) {
        String procedureName = "buscar_restaurantes";
        String schemaName = "dbo";

        // Los filtros viajan al SP como JSON y se leen con OPENJSON
        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("valores_dominio", filtros.getValoresDominio() == null ? null : gson.toJson(filtros.getValoresDominio()))
                .addValue("barrio", filtros.getBarrio());

        return simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                ResultadoBusqueda.class);
    }

    // Req 45: alta o modificación de una sucursal recibida del restaurante
    public void insUpdSucursal(int nroRestaurante, SucursalExterna sucursal) {
        String procedureName = "ins_upd_sucursal_restaurante";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_restaurante", nroRestaurante)
                .addValue("nro_sucursal", sucursal.getNroSucursal())
                .addValue("nom_sucursal", sucursal.getNomSucursal())
                .addValue("calle", sucursal.getCalle())
                .addValue("nro_calle", sucursal.getNroCalle())
                .addValue("barrio", sucursal.getBarrio())
                .addValue("nom_localidad", sucursal.getNomLocalidad())
                .addValue("cod_postal", sucursal.getCodPostal())
                .addValue("telefonos", sucursal.getTelefonos())
                .addValue("total_comensales", sucursal.getTotalComensales())
                .addValue("min_tolerencia_reserva", sucursal.getMinTolerenciaReserva())
                .addValue("nom_categoria", sucursal.getNomCategoria())
                .addValue("turnos", sucursal.getTurnos())
                .addValue("zonas", sucursal.getZonas())
                .addValue("tipos_comidas", sucursal.getTiposComidas())
                .addValue("especialidades", sucursal.getEspecialidades())
                .addValue("estilos", sucursal.getEstilos());

        simpleJdbcCallFactory.execute(procedureName, schemaName, params);
    }

    public void updDescripcion(int nroRestaurante, String descripcion) {
        String procedureName = "upd_descripcion_restaurante"; //llama directamente por nombre de procedure
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_restaurante", nroRestaurante)
                .addValue("descripcion", descripcion);
        simpleJdbcCallFactory.execute(procedureName, schemaName, params);

    }

    // Req 44: guarda un plato del menú que mandó el restaurante
    public void insUpdPlato(int nroRestaurante, PlatoExterno plato) {
        String procedureName = "ins_upd_plato_restaurante";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_restaurante", nroRestaurante)
                .addValue("nro_plato", plato.getNroPlato())
                .addValue("nom_plato", plato.getNomPlato())
                .addValue("descripcion", plato.getDescripcion())
                .addValue("precio", plato.getPrecio());
        simpleJdbcCallFactory.execute(procedureName, schemaName, params);
    }

    // Req 25: todos los restaurantes (también los dados de baja) con su configuración REST o SOAP
    public List<RestauranteAdmin> getRestaurantesAdmin() {
        String procedureName = "get_restaurantes_admin";
        String schemaName = "dbo";

        return simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                "resultSet",
                RestauranteAdmin.class);
    }

    // Req 26: devuelve el número del restaurante nuevo (parámetro OUTPUT, como ins_localidad)
    public Integer insRestaurante(RestauranteAdmin restaurante) {
        String procedureName = "ins_restaurante";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("razon_social", restaurante.getRazonSocial())
                .addValue("cuit", restaurante.getCuit())
                .addValue("descripcion", restaurante.getDescripcion())
                .addValue("tipo_servicio", restaurante.getTipoServicio())
                .addValue("url_servicio", restaurante.getUrlServicio())
                .addValue("token", restaurante.getToken())
                .addValue("username", restaurante.getUsername())
                .addValue("password", restaurante.getPassword())
                .addValue("namespace", restaurante.getNamespace())
                .addValue("service_name", restaurante.getServiceName())
                .addValue("port_name", restaurante.getPortName())
                .addValue("nro_restaurante", null, Types.INTEGER); //OUTPUT

        Map<String, Object> out = simpleJdbcCallFactory.executeWithOutputs(procedureName, schemaName, params);

        return (Integer) out.get("nro_restaurante");
    }

    // Req 27
    public void updRestaurante(int nroRestaurante, RestauranteAdmin restaurante) {
        String procedureName = "upd_restaurante";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_restaurante", nroRestaurante)
                .addValue("razon_social", restaurante.getRazonSocial())
                .addValue("cuit", restaurante.getCuit())
                .addValue("descripcion", restaurante.getDescripcion())
                .addValue("habilitado", restaurante.isHabilitado())
                .addValue("tipo_servicio", restaurante.getTipoServicio())
                .addValue("url_servicio", restaurante.getUrlServicio())
                .addValue("token", restaurante.getToken())
                .addValue("username", restaurante.getUsername())
                .addValue("password", restaurante.getPassword())
                .addValue("namespace", restaurante.getNamespace())
                .addValue("service_name", restaurante.getServiceName())
                .addValue("port_name", restaurante.getPortName());

        simpleJdbcCallFactory.execute(procedureName, schemaName, params);
    }

    // Req 28: baja lógica (habilitado = 0)
    public void bajaRestaurante(int nroRestaurante) {
        String procedureName = "upd_restaurante_baja";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_restaurante", nroRestaurante);

        simpleJdbcCallFactory.execute(procedureName, schemaName, params);
    }
 }
