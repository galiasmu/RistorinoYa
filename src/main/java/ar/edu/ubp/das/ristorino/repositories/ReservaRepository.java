package ar.edu.ubp.das.ristorino.repositories;

import ar.edu.ubp.das.ristorino.beans.*;
import ar.edu.ubp.das.ristorino.components.SimpleJdbcCallFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

// Repository de reservas: SPs del fee vigente y para guardar, listar, cancelar y modificar reservas
@Repository
public class ReservaRepository {

    @Autowired
    private SimpleJdbcCallFactory simpleJdbcCallFactory;

    public Costo getCostoVigente(String tipoCosto) {
        String procedureName = "get_costo_vigente";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("tipo_costo", tipoCosto);

        List<Costo> result = simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                Costo.class);

        return result.isEmpty() ? null : result.get(0);
    }

    // Guarda en el portal una reserva que el restaurante ya confirmó
    public Integer insReserva(int nroCliente, ReservaRequest reserva, BigDecimal costoReserva, String codReservaSucursal) {
        String procedureName = "ins_reserva_restaurante";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_cliente", nroCliente)
                .addValue("nro_restaurante", reserva.getNroRestaurante())
                .addValue("nro_sucursal", reserva.getNroSucursal())
                .addValue("cod_zona", reserva.getCodZona())
                .addValue("fecha_reserva", Date.valueOf(LocalDate.parse(reserva.getFecha())))
                .addValue("hora_reserva", Time.valueOf(LocalTime.parse(reserva.getHora())))
                .addValue("cant_adultos", reserva.getCantAdultos())
                .addValue("cant_menores", reserva.getCantMenores())
                .addValue("costo_reserva", costoReserva)
                .addValue("cod_reserva_sucursal", codReservaSucursal)
                .addValue("nro_reserva", null, Types.INTEGER); //OUTPUT

        Map<String, Object> out = simpleJdbcCallFactory.executeWithOutputs(procedureName, schemaName, params);

        return (Integer) out.get("nro_reserva");
    }

    public List<ReservaCliente> getReservasCliente(int nroCliente, String codIdioma, ReservaCriteria criteria) {
        String procedureName = "get_reservas_cliente";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_cliente", nroCliente)
                .addValue("cod_idioma", codIdioma)
                .addValue("cod_estado", criteria.getCodEstado())
                .addValue("fecha_desde", criteria.getFechaDesde() == null ? null : Date.valueOf(LocalDate.parse(criteria.getFechaDesde())))
                .addValue("fecha_hasta", criteria.getFechaHasta() == null ? null : Date.valueOf(LocalDate.parse(criteria.getFechaHasta())));

        return simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                ReservaCliente.class);
    }
    public void cancelarReserva(int nroCliente, int nroReserva) {
        String procedureName = "upd_reserva_cancelada";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_cliente", nroCliente)
                .addValue("nro_reserva", nroReserva);


        simpleJdbcCallFactory.execute(procedureName, schemaName, params);
    }
    //Obtengo una reserva de un cliente especifico
    public ReservaCliente getReservaCliente(int nroCliente, int nroReserva) {
        String procedureName = "get_reserva_cliente";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_cliente", nroCliente)
                .addValue("nro_reserva", nroReserva);

        List<ReservaCliente> result = simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                ReservaCliente.class);

        return result.isEmpty() ? null : result.get(0);
    }

    public void modificarReserva(int nroCliente, int nroReserva, ReservaRequest reserva ) {
        String procedureName = "upd_reserva_modificada";
        String schemaName = "dbo";


        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_cliente", nroCliente)
                .addValue("nro_reserva", nroReserva)
                .addValue("fecha_reserva", Date.valueOf(LocalDate.parse(reserva.getFecha())))
                .addValue("hora_reserva", Time.valueOf(LocalTime.parse(reserva.getHora())))
                .addValue("cant_adultos", reserva.getCantAdultos())
                .addValue("cant_menores", reserva.getCantMenores());

        simpleJdbcCallFactory.execute(procedureName, schemaName, params);


    }


}
