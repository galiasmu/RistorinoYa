package ar.edu.ubp.das.ristorino.beans;

import java.math.BigDecimal;

// Clic registrado en el portal que todavía no se informó al restaurante.
public class ClickPendiente {
    private int nroRestaurante;
    private int nroIdioma;
    private int nroContenido;
    private int nroClick;
    private String codContenidoRestaurante;
    private String fechaHoraRegistro;
    private BigDecimal costoClick;
    private String apellido;
    private String nombre;
    private String correo;
    private String telefonos;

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

    public int getNroClick() {
        return nroClick;
    }

    public void setNroClick(int nroClick) {
        this.nroClick = nroClick;
    }

    public String getCodContenidoRestaurante() {
        return codContenidoRestaurante;
    }

    public void setCodContenidoRestaurante(String codContenidoRestaurante) {
        this.codContenidoRestaurante = codContenidoRestaurante;
    }

    public String getFechaHoraRegistro() {
        return fechaHoraRegistro;
    }

    public void setFechaHoraRegistro(String fechaHoraRegistro) {
        this.fechaHoraRegistro = fechaHoraRegistro;
    }

    public BigDecimal getCostoClick() {
        return costoClick;
    }

    public void setCostoClick(BigDecimal costoClick) {
        this.costoClick = costoClick;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getTelefonos() {
        return telefonos;
    }

    public void setTelefonos(String telefonos) {
        this.telefonos = telefonos;
    }
}
