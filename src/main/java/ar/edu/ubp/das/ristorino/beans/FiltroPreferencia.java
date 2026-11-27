package ar.edu.ubp.das.ristorino.beans;

// Un valor de preferencia (categoría + valor de dominio) usado como filtro.
public class FiltroPreferencia {
    private int codCategoria;
    private int nroValorDominio;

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
}
