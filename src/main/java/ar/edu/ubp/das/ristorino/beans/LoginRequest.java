package ar.edu.ubp.das.ristorino.beans;

// Datos del login (Req 2): correo y clave que manda la pantalla de login
public class LoginRequest {
    private String correo;
    private String clave;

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
}
