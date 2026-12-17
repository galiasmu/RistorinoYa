package ar.edu.ubp.das.ristorino.repositories;

import ar.edu.ubp.das.ristorino.beans.Resena;
import ar.edu.ubp.das.ristorino.beans.ResenaPendiente;
import ar.edu.ubp.das.ristorino.beans.ResenaRequest;
import ar.edu.ubp.das.ristorino.beans.ResenaResponse;
import ar.edu.ubp.das.ristorino.components.SimpleJdbcCallFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;

import java.util.List;

// Repository de reseñas: SPs para guardar reseñas, las de la ficha y las pendientes
@Repository
public class ResenaRepository {

    @Autowired
    private SimpleJdbcCallFactory simpleJdbcCallFactory;

    // El SP valida que la reserva o el pedido sea del cliente, esté concretado y sin evaluar
    public ResenaResponse insResena(int nroCliente, ResenaRequest resena) {
        String procedureName = "ins_resena_cliente";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_cliente", nroCliente)
                .addValue("nro_reserva", resena.getNroReserva())
                .addValue("nro_pedido", resena.getNroPedido())
                .addValue("puntaje", resena.getPuntaje())
                .addValue("comentario", resena.getComentario());

        return simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                ResenaResponse.class).get(0);
    }

    public List<Resena> getResenas(int nroRestaurante) {
        String procedureName = "get_resenas_restaurante";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_restaurante", nroRestaurante);

        return simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                Resena.class);
    }

    public List<ResenaPendiente> getResenasPendientes(int nroRestaurante) {
        String procedureName = "get_resenas_pendientes";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_restaurante", nroRestaurante);

        return simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                ResenaPendiente.class);
    }

    public void marcarResenaNotificada(int nroResena) {
        String procedureName = "upd_resena_notificada";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_resena", nroResena);

        simpleJdbcCallFactory.execute(procedureName, schemaName, params);
    }
}
