package ar.edu.ubp.das.ristorino.beans;

// Preferencia del cliente: categoría y valor que elige en el registro y en Mi perfil
public class PreferenciaCliente {
    private int codCategoria;
    private int nroValorDominio;
    private String observaciones;

    public int getCodCategoria() {
        return codCategoria;
    }

    public void setCodCategoria(int codCategoria) {
        this.codCategoria = codCategoria;
    }

    public int getNroValorDominio() {
        return nroValorDominio;
    }

    public void setNroValorDominio(int nroValorDominio) {
        this.nroValorDominio = nroValorDominio;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
