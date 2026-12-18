package ar.edu.ubp.das.ristorino.beans;

// Req 36: lo que devuelve la IA por cada restaurante recomendado: el motivo en español (es) y en inglés (en)
public class RecomendacionGenerada {
    private int nroRestaurante;
    private String es;
    private String en;

    public int getNroRestaurante() {
        return nroRestaurante;
    }

    public void setNroRestaurante(int nroRestaurante) {
        this.nroRestaurante = nroRestaurante;
    }

    public String getEs() {
        return es;
    }

    public void setEs(String es) {
        this.es = es;
    }

    public String getEn() {
        return en;
    }

    public void setEn(String en) {
        this.en = en;
    }
}
