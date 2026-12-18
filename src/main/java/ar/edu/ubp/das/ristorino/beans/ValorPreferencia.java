package ar.edu.ubp.das.ristorino.beans;

// Valor de una preferencia: categoría y valor para los combos de registro, perfil y filtros
public class ValorPreferencia {
    private int codCategoria;
    private String categoria;
    private int nroValorDominio;
    private String valorDominio;

    public int getCodCategoria() {
        return codCategoria;
    }

    public void setCodCategoria(int codCategoria) {
        this.codCategoria = codCategoria;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public int getNroValorDominio() {
        return nroValorDominio;
    }

    public void setNroValorDominio(int nroValorDominio) {
        this.nroValorDominio = nroValorDominio;
    }

    public String getValorDominio() {
        return valorDominio;
    }

    public void setValorDominio(String valorDominio) {
        this.valorDominio = valorDominio;
    }
}
