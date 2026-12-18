package ar.edu.ubp.das.ristorino.beans;

// Promo con texto de IA: fila de la pantalla de admin de contenidos
public class ContenidoAdmin {
    private int nroRestaurante;
    private String razonSocial;
    private String nomSucursal;
    private int nroContenido;
    private String codIdioma;
    private String contenidoAPublicar;
    private String contenidoPromocional;
    private String fechaIniVigencia;
    private String fechaFinVigencia;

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

    public String getNomSucursal() {
        return nomSucursal;
    }

    public void setNomSucursal(String nomSucursal) {
        this.nomSucursal = nomSucursal;
    }

    public int getNroContenido() {
        return nroContenido;
    }

    public void setNroContenido(int nroContenido) {
        this.nroContenido = nroContenido;
    }

    public String getCodIdioma() {
        return codIdioma;
    }

    public void setCodIdioma(String codIdioma) {
        this.codIdioma = codIdioma;
    }

    public String getContenidoAPublicar() {
        return contenidoAPublicar;
    }

    public void setContenidoAPublicar(String contenidoAPublicar) {
        this.contenidoAPublicar = contenidoAPublicar;
    }

    public String getContenidoPromocional() {
        return contenidoPromocional;
    }

    public void setContenidoPromocional(String contenidoPromocional) {
        this.contenidoPromocional = contenidoPromocional;
    }

    public String getFechaIniVigencia() {
        return fechaIniVigencia;
    }

    public void setFechaIniVigencia(String fechaIniVigencia) {
        this.fechaIniVigencia = fechaIniVigencia;
    }

    public String getFechaFinVigencia() {
        return fechaFinVigencia;
    }

    public void setFechaFinVigencia(String fechaFinVigencia) {
        this.fechaFinVigencia = fechaFinVigencia;
    }
}
