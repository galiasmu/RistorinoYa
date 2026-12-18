package ar.edu.ubp.das.ristorino.beans;

// Req 13: una recomendación guardada, como la ve el cliente (en su idioma)
public class Recomendacion {
    private int nroRestaurante;
    private String razonSocial;
    private String motivo;

    public int getNroRestaurante() {
        return nroRestaurante;
    }

    public void setNroRestaurante(int nroRestaurante) {
        this.nroRestaurante = nroRestaurante;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
}
