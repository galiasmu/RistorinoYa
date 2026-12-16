package ar.edu.ubp.das.ristorino.repositories;

import ar.edu.ubp.das.ristorino.beans.MetricaCriteria;
import ar.edu.ubp.das.ristorino.beans.MetricaRestaurante;
import ar.edu.ubp.das.ristorino.beans.Metricas;
import ar.edu.ubp.das.ristorino.components.SimpleJdbcCallFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

// Req 29: métricas de uso entre dos fechas
@Repository
public class MetricaRepository {

    @Autowired
    private SimpleJdbcCallFactory simpleJdbcCallFactory;

    public Metricas getMetricas(MetricaCriteria criteria) {
        String procedureName = "get_metricas";
        String schemaName = "dbo";

        List<Metricas> result = simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                parametros(criteria),
                "resultSet",
                Metricas.class);

        return result.get(0);
    }

    public List<MetricaRestaurante> getMetricasRestaurantes(MetricaCriteria criteria) {
        String procedureName = "get_metricas_restaurantes";
        String schemaName = "dbo";

        return simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                parametros(criteria),
                "resultSet",
                MetricaRestaurante.class);
    }

    private SqlParameterSource parametros(MetricaCriteria criteria) {
        return new MapSqlParameterSource()
                .addValue("fecha_desde", Date.valueOf(LocalDate.parse(criteria.getFechaDesde())))
                .addValue("fecha_hasta", Date.valueOf(LocalDate.parse(criteria.getFechaHasta())));
    }
}
