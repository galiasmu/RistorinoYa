package ar.edu.ubp.das.ristorino.repositories;


import ar.edu.ubp.das.ristorino.beans.Costo;
import ar.edu.ubp.das.ristorino.beans.Liquidacion;
import ar.edu.ubp.das.ristorino.beans.LiquidacionCriteria;
import ar.edu.ubp.das.ristorino.components.SimpleJdbcCallFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

// Repository de liquidación: SPs de la liquidación mensual y de las tasas (costos)
@Repository
public class LiquidacionRepository {
    @Autowired
    private SimpleJdbcCallFactory simpleJdbcCallFactory;
    public List<Liquidacion> getLiquidacionMensual(LiquidacionCriteria criteria) {
        String procedureName = "get_liquidacion_mensual";
        String schemaName = "dbo";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("anio", criteria.getAnio())
                .addValue("mes", criteria.getMes());

        return simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                Liquidacion.class);
    }

    // Req 31: todas las tasas (vigentes y anteriores)
    public List<Costo> getCostos() {
        String procedureName = "get_costos";
        String schemaName = "dbo";

        return simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                "resultSet",
                Costo.class);
    }

    // Req 31: tasa nueva desde una fecha (la anterior vence el día antes)
    public void insCosto(Costo costo) {
        String procedureName = "ins_costo";
        String schemaName = "dbo";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("tipo_costo", costo.getTipoCosto())
                .addValue("fecha_ini_vigencia", Date.valueOf(LocalDate.parse(costo.getFechaIniVigencia())))
                .addValue("monto", costo.getMonto());

        simpleJdbcCallFactory.execute(procedureName, schemaName, params);
    }

}
