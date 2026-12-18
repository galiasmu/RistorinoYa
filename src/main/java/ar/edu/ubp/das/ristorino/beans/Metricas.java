package ar.edu.ubp.das.ristorino.beans;

import java.util.List;

// Métricas del portal (Req 29): totales entre dos fechas más la lista por restaurante
public class Metricas {
    private int cantClientes;
    private int cantReservas;
    private int cantCanceladas;
    private int cantClicks;
    private int cantFavoritos;
    private List<MetricaRestaurante> restaurantes;

    public int getCantClientes() {
        return cantClientes;
    }

    public void setCantClientes(int cantClientes) {
        this.cantClientes = cantClientes;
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

    public List<MetricaRestaurante> getRestaurantes() {
        return restaurantes;
    }

    public void setRestaurantes(List<MetricaRestaurante> restaurantes) {
        this.restaurantes = restaurantes;
    }
}
