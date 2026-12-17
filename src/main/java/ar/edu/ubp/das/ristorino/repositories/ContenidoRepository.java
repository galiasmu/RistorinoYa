package ar.edu.ubp.das.ristorino.repositories;

import ar.edu.ubp.das.ristorino.beans.ClickPendiente;
import ar.edu.ubp.das.ristorino.beans.Contenido;
import ar.edu.ubp.das.ristorino.beans.ContenidoAdmin;
import ar.edu.ubp.das.ristorino.beans.ContenidoCriteria;
import ar.edu.ubp.das.ristorino.beans.ContenidoSinGenerar;
import ar.edu.ubp.das.ristorino.beans.restaurante.ContenidoExterno;
import ar.edu.ubp.das.ristorino.components.SimpleJdbcCallFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Types;
import java.util.List;
import java.util.Map;

// Repository de promos: SPs de promos vigentes, sincronización, textos de IA y clics
@Repository
public class ContenidoRepository {

    @Autowired
    private SimpleJdbcCallFactory simpleJdbcCallFactory;

    public List<Contenido> getContenidosVigentes(String codIdioma, Integer nroRestaurante) {
        String procedureName = "get_contenidos_vigentes";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("cod_idioma", codIdioma)
                .addValue("nro_restaurante", nroRestaurante);

        return simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                Contenido.class);
    }

    // Req 46: alta o modificación de un contenido recibido del restaurante.
    // diasVigencia sale de la regla DIAS_VIGENCIA_PROMOS (Req 30)
    public void insUpdContenido(int nroRestaurante, ContenidoExterno contenido, int diasVigencia) {
        String procedureName = "ins_upd_contenido_restaurante";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_restaurante", nroRestaurante)
                .addValue("cod_contenido_restaurante", String.valueOf(contenido.getNroContenido()))
                .addValue("nro_sucursal", contenido.getNroSucursal())
                .addValue("contenido_a_publicar", contenido.getContenidoAPublicar())
                .addValue("imagen_a_publicar", contenido.getImagenAPublicar())
                .addValue("costo_click", contenido.getCostoClick())
                .addValue("dias_vigencia", diasVigencia);

        simpleJdbcCallFactory.execute(procedureName, schemaName, params);
    }

    public List<ContenidoSinGenerar> getContenidosSinGenerar() {
        String procedureName = "get_contenidos_sin_generar";
        String schemaName = "dbo";

        return simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                "resultSet",
                ContenidoSinGenerar.class);
    }

    // Req 48: guarda el texto generado por IA en un idioma ("es" o "en")
    public void insUpdContenidoPromocional(ContenidoSinGenerar contenido, String codIdioma, String contenidoPromocional) {
        String procedureName = "ins_upd_contenido_promocional";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_restaurante", contenido.getNroRestaurante())
                .addValue("nro_contenido", contenido.getNroContenido())
                .addValue("cod_idioma", codIdioma)
                .addValue("contenido_promocional", contenidoPromocional);

        simpleJdbcCallFactory.execute(procedureName, schemaName, params);
    }

    // costoClick: el fee vigente de la tabla costos (Req 31)
    public Integer insClick(int nroRestaurante, int nroIdioma, int nroContenido, Integer nroCliente, BigDecimal costoClick) {
        String procedureName = "ins_click_contenido";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_restaurante", nroRestaurante)
                .addValue("nro_idioma", nroIdioma)
                .addValue("nro_contenido", nroContenido)
                .addValue("nro_cliente", nroCliente)
                .addValue("costo_click", costoClick)
                .addValue("nro_click", null, Types.INTEGER); //OUTPUT

        Map<String, Object> out = simpleJdbcCallFactory.executeWithOutputs(procedureName, schemaName, params);

        return (Integer) out.get("nro_click");
    }

    public List<ClickPendiente> getClicksPendientes(int nroRestaurante) {
        String procedureName = "get_clicks_pendientes";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_restaurante", nroRestaurante);

        return simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                ClickPendiente.class);
    }

    public void marcarClickNotificado(ClickPendiente click) {
        String procedureName = "upd_click_notificado";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_restaurante", click.getNroRestaurante())
                .addValue("nro_idioma", click.getNroIdioma())
                .addValue("nro_contenido", click.getNroContenido())
                .addValue("nro_click", click.getNroClick());

        simpleJdbcCallFactory.execute(procedureName, schemaName, params);
    }

    // Req 32: textos generados por la IA, con filtros por restaurante, idioma y vigencia
    public List<ContenidoAdmin> getContenidosGenerados(ContenidoCriteria criteria) {
        String procedureName = "get_contenidos_generados";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_restaurante", criteria.getNroRestaurante())
                .addValue("cod_idioma", criteria.getCodIdioma())
                .addValue("solo_vigentes", criteria.isSoloVigentes());

        return simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                ContenidoAdmin.class);
    }

    // Req 33: borra el texto de la IA (en los dos idiomas) de una promo
    public void eliminarContenidoGenerado(int nroRestaurante, int nroContenido) {
        String procedureName = "del_contenido_promocional";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_restaurante", nroRestaurante)
                .addValue("nro_contenido", nroContenido);

        simpleJdbcCallFactory.execute(procedureName, schemaName, params);
    }
}
