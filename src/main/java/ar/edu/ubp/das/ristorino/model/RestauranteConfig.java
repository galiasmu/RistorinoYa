package ar.edu.ubp.das.ristorino.model;

// Configuración de la integración con un restaurante (tabla configuracion_restaurantes)
public abstract class RestauranteConfig {
    private int nroRestaurante;
    private String tipoServicio;  // Tipo de servicio ('SOAP' o 'REST')
    private String urlServicio;   // URL base (REST) o URL del WSDL (SOAP)
    private String username;      // Usuario para autenticación
    private String password;      // Contraseña para autenticación

    public int getNroRestaurante() {
        return nroRestaurante;
    }

    public void setNroRestaurante(int nroRestaurante) {
        this.nroRestaurante = nroRestaurante;
    }

    public String getTipoServicio() {
        return tipoServicio;
    }

    public void setTipoServicio(String tipoServicio) {
        this.tipoServicio = tipoServicio;
    }

    public String getUrlServicio() {
        return urlServicio;
    }

    public void setUrlServicio(String urlServicio) {
        this.urlServicio = urlServicio;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
