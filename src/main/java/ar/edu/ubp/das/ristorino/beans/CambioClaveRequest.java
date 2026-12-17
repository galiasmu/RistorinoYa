package ar.edu.ubp.das.ristorino.beans;

// Bean del cambio de clave: clave actual y nueva que manda Mi perfil
public class CambioClaveRequest {
    String claveNueva;
    String claveActual;

    public String getClaveActual() {
        return claveActual;
    }

    public void setClaveActual(String claveActual) {
        this.claveActual = claveActual;
    }

    public String getClaveNueva() {
        return claveNueva;
    }

    public void setClaveNueva(String claveNueva) {
        this.claveNueva = claveNueva;
    }
}
