package ar.edu.ubp.das.ristorino.services;

import ar.edu.ubp.das.ristorino.beans.Costo;
import ar.edu.ubp.das.ristorino.beans.Liquidacion;
import ar.edu.ubp.das.ristorino.beans.LiquidacionCriteria;

import java.util.List;

// Interfaz del service de liquidación: liquidación mensual y tasas; la usan LiquidacionResource y CostoResource
public interface LiquidacionService {
    List<Liquidacion> getLiquidacionMensual(LiquidacionCriteria criteria);

    // Req 31: tasas por reserva y por clic
    List<Costo> getCostos();

    void insCosto(Costo costo);
}
