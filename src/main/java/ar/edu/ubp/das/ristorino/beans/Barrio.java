package ar.edu.ubp.das.ristorino.beans;

// Bean de un barrio: lo devuelve GET /catalogo/barrios para el filtro de búsqueda
public class Barrio {
    private String barrio;

    public String getBarrio() {
        return barrio;
    }

    public void setBarrio(String barrio) {
        this.barrio = barrio;
    }
}
