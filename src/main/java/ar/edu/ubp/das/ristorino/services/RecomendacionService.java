package ar.edu.ubp.das.ristorino.services;

import ar.edu.ubp.das.ristorino.beans.Recomendacion;

import java.util.List;

public interface RecomendacionService {

    // Req 13: las recomendaciones que ya tiene guardadas el cliente
    List<Recomendacion> getRecomendaciones(int nroCliente, String codIdioma);

    // Req 36 y 49: le pide a la IA recomendaciones nuevas y las guarda
    List<Recomendacion> generarRecomendaciones(int nroCliente, String codIdioma);
}
