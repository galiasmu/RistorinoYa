package ar.edu.ubp.das.ristorino.beans;

import java.util.List;

// Alta de usuario (Req 1).
public class RegistroRequest {
    private String apellido;
    private String nombre;
    private String correo;
    private String clave;
    private String confirmacionClave;
    private String telefonos;
    private String nroDocumento;
    private String direccion;
    private Integer nroLocalidad;
    private List<PreferenciaCliente> preferencias;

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

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }

    public String getConfirmacionClave() {
        return confirmacionClave;
    }

    public void setConfirmacionClave(String confirmacionClave) {
        this.confirmacionClave = confirmacionClave;
    }

    public String getTelefonos() {
        return telefonos;
    }

    public void setTelefonos(String telefonos) {
        this.telefonos = telefonos;
    }

    public String getNroDocumento() {
        return nroDocumento;
    }

    public void setNroDocumento(String nroDocumento) {
        this.nroDocumento = nroDocumento;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public Integer getNroLocalidad() {
        return nroLocalidad;
    }

    public void setNroLocalidad(Integer nroLocalidad) {
        this.nroLocalidad = nroLocalidad;
    }

    public List<PreferenciaCliente> getPreferencias() {
        return preferencias;
    }

    public void setPreferencias(List<PreferenciaCliente> preferencias) {
        this.preferencias = preferencias;
    }
}
