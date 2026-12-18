package ar.edu.ubp.das.ristorino.repositories;

import ar.edu.ubp.das.ristorino.beans.Recomendacion;
import ar.edu.ubp.das.ristorino.components.SimpleJdbcCallFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;

import java.util.List;

// Req 13 y 49: recomendaciones de la IA guardadas para cada cliente
@Repository
public class RecomendacionRepository {

    @Autowired
    private SimpleJdbcCallFactory simpleJdbcCallFactory;

    public List<Recomendacion> getRecomendaciones(int nroCliente, String codIdioma) {
        String procedureName = "get_recomendaciones_cliente";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_cliente", nroCliente)
                .addValue("cod_idioma", codIdioma);

        return simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                Recomendacion.class);
    }

    public void delRecomendaciones(int nroCliente) {
        String procedureName = "del_recomendaciones_cliente";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_cliente", nroCliente);

        simpleJdbcCallFactory.execute(procedureName, schemaName, params);
    }

    public void insRecomendacion(int nroCliente, int nroRestaurante, String codIdioma, String motivo) {
        String procedureName = "ins_recomendacion_cliente";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_cliente", nroCliente)
                .addValue("nro_restaurante", nroRestaurante)
                .addValue("cod_idioma", codIdioma)
                .addValue("motivo", motivo);

        simpleJdbcCallFactory.execute(procedureName, schemaName, params);
    }
}
