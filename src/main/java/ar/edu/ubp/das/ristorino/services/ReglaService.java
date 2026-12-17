package ar.edu.ubp.das.ristorino.services;

import ar.edu.ubp.das.ristorino.beans.Regla;

import java.util.List;

// Interfaz del service de reglas: las reglas del portal que configura el admin (como el máximo de comensales); la usa ReglaResource
public interface ReglaService {

    // Req 30
    List<Regla> getReglas();

    void modificarReglas(List<Regla> reglas);
}
