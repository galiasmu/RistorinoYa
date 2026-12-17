package ar.edu.ubp.das.ristorino.repositories;

import ar.edu.ubp.das.ristorino.beans.PedidoCliente;
import ar.edu.ubp.das.ristorino.beans.PedidoRequest;
import ar.edu.ubp.das.ristorino.beans.ReservaCriteria;
import ar.edu.ubp.das.ristorino.components.SimpleJdbcCallFactory;
import com.google.gson.Gson;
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

// Repository de pedidos: SPs para guardar, listar, cancelar y modificar pedidos en el portal
@Repository
public class PedidoRepository {

    @Autowired
    private SimpleJdbcCallFactory simpleJdbcCallFactory;

    // Los platos viajan al SP como JSON y el SP los lee con OPENJSON
    private final Gson gson = new Gson();

    // Guarda en el portal un pedido que el restaurante ya confirmó
    public Integer insPedido(int nroCliente, PedidoRequest pedido, BigDecimal importeTotal, String codPedidoSucursal) {
        String procedureName = "ins_pedido_restaurante";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_cliente", nroCliente)
                .addValue("nro_restaurante", pedido.getNroRestaurante())
                .addValue("nro_sucursal", pedido.getNroSucursal())
                .addValue("fecha_retiro", Date.valueOf(LocalDate.parse(pedido.getFechaRetiro())))
                .addValue("hora_retiro", Time.valueOf(LocalTime.parse(pedido.getHoraRetiro())))
                .addValue("importe_total", importeTotal)
                .addValue("cod_pedido_sucursal", codPedidoSucursal)
                .addValue("items", gson.toJson(pedido.getItems()))
                .addValue("nro_pedido", null, Types.INTEGER); //OUTPUT

        Map<String, Object> out = simpleJdbcCallFactory.executeWithOutputs(procedureName, schemaName, params);

        return (Integer) out.get("nro_pedido");
    }

    // Req 16: los filtros son los mismos que los de las reservas
    public List<PedidoCliente> getPedidosCliente(int nroCliente, String codIdioma, ReservaCriteria criteria) {
        String procedureName = "get_pedidos_cliente";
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
                PedidoCliente.class);
    }

    // Un pedido del cliente: el restaurante y el código que generó el restaurante
    public PedidoCliente getPedidoCliente(int nroCliente, int nroPedido) {
        String procedureName = "get_pedido_cliente";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_cliente", nroCliente)
                .addValue("nro_pedido", nroPedido);

        List<PedidoCliente> result = simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                PedidoCliente.class);

        return result.isEmpty() ? null : result.get(0);
    }

    public void cancelarPedido(int nroCliente, int nroPedido) {
        String procedureName = "upd_pedido_cancelado";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_cliente", nroCliente)
                .addValue("nro_pedido", nroPedido);

        simpleJdbcCallFactory.execute(procedureName, schemaName, params);
    }

    public void modificarPedido(int nroCliente, int nroPedido, PedidoRequest pedido, BigDecimal importeTotal) {
        String procedureName = "upd_pedido_modificado";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_cliente", nroCliente)
                .addValue("nro_pedido", nroPedido)
                .addValue("fecha_retiro", Date.valueOf(LocalDate.parse(pedido.getFechaRetiro())))
                .addValue("hora_retiro", Time.valueOf(LocalTime.parse(pedido.getHoraRetiro())))
                .addValue("importe_total", importeTotal)
                .addValue("items", gson.toJson(pedido.getItems()));

        simpleJdbcCallFactory.execute(procedureName, schemaName, params);
    }
}
