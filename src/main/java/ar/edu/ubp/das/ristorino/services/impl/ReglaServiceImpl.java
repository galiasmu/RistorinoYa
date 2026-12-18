package ar.edu.ubp.das.ristorino.services.impl;

import ar.edu.ubp.das.ristorino.beans.Regla;
import ar.edu.ubp.das.ristorino.repositories.ReglaRepository;
import ar.edu.ubp.das.ristorino.services.ReglaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Lógica de reglas: lee y guarda las reglas con ReglaRepository (todas juntas, @Transactional)
@Service
@Transactional
public class ReglaServiceImpl implements ReglaService {

    @Autowired
    private ReglaRepository reglaRepository;

    @Override
    public List<Regla> getReglas() {
        return reglaRepository.getReglas();
    }

    // Se guardan todas juntas: si una falla, @Transactional deshace las demás
    @Override
    public void modificarReglas(List<Regla> reglas) {
        for (Regla regla : reglas) {
            reglaRepository.updRegla(regla);
        }
    }
}
