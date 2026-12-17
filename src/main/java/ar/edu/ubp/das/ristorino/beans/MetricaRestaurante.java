package ar.edu.ubp.das.ristorino.beans;

// Métricas de un restaurante: reservas, clics, favoritos y estado de su servicio
public class MetricaRestaurante {
    private int nroRestaurante;
    private String razonSocial;
    private int cantReservas;
    private int cantCanceladas;
    private int cantComensales;
    private int cantClicks;
    private int cantFavoritos;
    private Long tiempoRespuesta;
    private String estadoServicio;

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

    public int getCantReservas() {
        return cantReservas;
    }

    public void setCantReservas(int cantReservas) {
        this.cantReservas = cantReservas;
    }

    public int getCantCanceladas() {
        return cantCanceladas;
    }

    public void setCantCanceladas(int cantCanceladas) {
        this.cantCanceladas = cantCanceladas;
    }

    public int getCantComensales() {
        return cantComensales;
    }

    public void setCantComensales(int cantComensales) {
        this.cantComensales = cantComensales;
    }

    public int getCantClicks() {
        return cantClicks;
    }

    public void setCantClicks(int cantClicks) {
        this.cantClicks = cantClicks;
    }

    public int getCantFavoritos() {
        return cantFavoritos;
    }

    public void setCantFavoritos(int cantFavoritos) {
        this.cantFavoritos = cantFavoritos;
    }

    public Long getTiempoRespuesta() {
        return tiempoRespuesta;
    }

    public void setTiempoRespuesta(Long tiempoRespuesta) {
        this.tiempoRespuesta = tiempoRespuesta;
    }

    public String getEstadoServicio() {
        return estadoServicio;
    }

    public void setEstadoServicio(String estadoServicio) {
        this.estadoServicio = estadoServicio;
    }
}
