package ar.edu.ubp.das.ristorino.beans;

// Clic del usuario en un contenido (Req 50).
public class ClickRequest {
    private int nroRestaurante;
    private int nroIdioma;
    private int nroContenido;

    public int getNroRestaurante() {
        return nroRestaurante;
    }

    public void setNroRestaurante(int nroRestaurante) {
        this.nroRestaurante = nroRestaurante;
    }

    public int getNroIdioma() {
        return nroIdioma;
    }

    public void setNroIdioma(int nroIdioma) {
        this.nroIdioma = nroIdioma;
    }

    public int getNroContenido() {
        return nroContenido;
    }

    public void setNroContenido(int nroContenido) {
        this.nroContenido = nroContenido;
    }
}
