package ar.edu.ubp.das.ristorino.beans;

// Filtros de contenidos: restaurante, idioma y solo vigentes, para el admin de contenidos
public class ContenidoCriteria {
    private Integer nroRestaurante;
    private String codIdioma;
    private boolean soloVigentes;

    public Integer getNroRestaurante() {
        return nroRestaurante;
    }

    public void setNroRestaurante(Integer nroRestaurante) {
        this.nroRestaurante = nroRestaurante;
    }

    public String getCodIdioma() {
        return codIdioma;
    }

    public void setCodIdioma(String codIdioma) {
        this.codIdioma = codIdioma;
    }

    public boolean isSoloVigentes() {
        return soloVigentes;
    }

    public void setSoloVigentes(boolean soloVigentes) {
        this.soloVigentes = soloVigentes;
    }
}
