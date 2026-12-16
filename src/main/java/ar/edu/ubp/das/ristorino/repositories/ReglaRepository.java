package ar.edu.ubp.das.ristorino.repositories;

import ar.edu.ubp.das.ristorino.beans.Regla;
import ar.edu.ubp.das.ristorino.components.SimpleJdbcCallFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;

import java.util.List;

// Req 30: reglas de funcionamiento del portal (tabla reglas_portal)
@Repository
public class ReglaRepository {

    @Autowired
    private SimpleJdbcCallFactory simpleJdbcCallFactory;

    public List<Regla> getReglas() {
        String procedureName = "get_reglas_portal";
        String schemaName = "dbo";

        return simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                "resultSet",
                Regla.class);
    }

    public Regla getRegla(String codRegla) {
        String procedureName = "get_regla_portal";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("cod_regla", codRegla);

        List<Regla> result = simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                Regla.class);

        return result.isEmpty() ? null : result.get(0);
    }

    public void updRegla(Regla regla) {
        String procedureName = "upd_regla_portal";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("cod_regla", regla.getCodRegla())
                .addValue("valor", regla.getValor());

        simpleJdbcCallFactory.execute(procedureName, schemaName, params);
    }
}
