package ar.edu.ubp.das.ristorino.repositories;

import ar.edu.ubp.das.ristorino.beans.Restaurante;
import ar.edu.ubp.das.ristorino.components.SimpleJdbcCallFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;

import java.util.List;

// Req 21: restaurantes favoritos del cliente
@Repository
public class FavoritoRepository {

    @Autowired
    private SimpleJdbcCallFactory simpleJdbcCallFactory;

    public List<Restaurante> getFavoritos(int nroCliente) {
        String procedureName = "get_favoritos_cliente";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_cliente", nroCliente);

        return simpleJdbcCallFactory.executeQuery(
                procedureName,
                schemaName,
                params,
                "resultSet",
                Restaurante.class);
    }

    public void insFavorito(int nroCliente, int nroRestaurante) {
        String procedureName = "ins_favorito_cliente";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_cliente", nroCliente)
                .addValue("nro_restaurante", nroRestaurante);

        simpleJdbcCallFactory.execute(procedureName, schemaName, params);
    }

    public void delFavorito(int nroCliente, int nroRestaurante) {
        String procedureName = "del_favorito_cliente";
        String schemaName = "dbo";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("nro_cliente", nroCliente)
                .addValue("nro_restaurante", nroRestaurante);

        simpleJdbcCallFactory.execute(procedureName, schemaName, params);
    }
}
