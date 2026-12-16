package ar.edu.ubp.das.ristorino.services;

import ar.edu.ubp.das.ristorino.beans.Regla;

import java.util.List;

public interface ReglaService {

    // Req 30
    List<Regla> getReglas();

    void modificarReglas(List<Regla> reglas);
}
