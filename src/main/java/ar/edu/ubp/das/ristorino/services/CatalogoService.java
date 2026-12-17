package ar.edu.ubp.das.ristorino.services;

import ar.edu.ubp.das.ristorino.beans.Barrio;
import ar.edu.ubp.das.ristorino.beans.EstadoReserva;
import ar.edu.ubp.das.ristorino.beans.Localidad;
import ar.edu.ubp.das.ristorino.beans.ValorPreferencia;

import java.util.List;

// Interfaz del service del catálogo: datos de los combos; la usa CatalogoResource
public interface CatalogoService {

    List<ValorPreferencia> getPreferencias(String codIdioma);

    List<Localidad> getLocalidades();

    List<Barrio> getBarrios();

    List<EstadoReserva> getEstadosReservas(String codIdioma);


}
