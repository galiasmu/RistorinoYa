package ar.edu.ubp.das.ristorino.services.impl;


import ar.edu.ubp.das.ristorino.beans.Costo;
import ar.edu.ubp.das.ristorino.beans.Liquidacion;
import ar.edu.ubp.das.ristorino.beans.LiquidacionCriteria;
import ar.edu.ubp.das.ristorino.repositories.LiquidacionRepository;
import ar.edu.ubp.das.ristorino.services.LiquidacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Lógica de liquidación: pasa directo a LiquidacionRepository
@Service
@Transactional
public class LiquidacionServiceImpl implements LiquidacionService {
    @Autowired
    private LiquidacionRepository liquidacionRepository;

    @Override
    public List<Liquidacion> getLiquidacionMensual(LiquidacionCriteria criteria) {
        return liquidacionRepository.getLiquidacionMensual(criteria);
    }

    @Override
    public List<Costo> getCostos() {
        return liquidacionRepository.getCostos();
    }

    @Override
    public void insCosto(Costo costo) {
        liquidacionRepository.insCosto(costo);
    }
}
