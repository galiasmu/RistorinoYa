package ar.edu.ubp.das.ristorino.beans;

import java.util.List;

// Búsqueda estructurada. Es también lo que devuelve el motor de IA al interpretar el lenguaje natural.
public class FiltrosBusqueda {
    private List<FiltroPreferencia> valoresDominio;
    private String barrio;

    public List<FiltroPreferencia> getValoresDominio() {
        return valoresDominio;
    }

    public void setValoresDominio(List<FiltroPreferencia> valoresDominio) {
        this.valoresDominio = valoresDominio;
    }

    public String getBarrio() {
        return barrio;
    }

    public void setBarrio(String barrio) {
        this.barrio = barrio;
    }
}
