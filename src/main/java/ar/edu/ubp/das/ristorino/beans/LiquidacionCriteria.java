package ar.edu.ubp.das.ristorino.beans;

// Año y mes de la liquidación: lo manda la pantalla de liquidación
public class LiquidacionCriteria {
    private int anio;
    private int mes;

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        this.anio = anio;
    }

    public int getMes() {
        return mes;
    }

    public void setMes(int mes) {
        this.mes = mes;
    }
}
