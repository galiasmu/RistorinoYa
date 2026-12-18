package ar.edu.ubp.das.ristorino.beans;

import java.math.BigDecimal;

// Fila de la liquidación mensual: reservas, clics y total a cobrar por restaurante
public class Liquidacion {
    private int nroRestaurante;
    private String razonSocial;
    private int cantReservas;
    private BigDecimal totalReservas;
    private int cantClicks;
    private BigDecimal totalClicks;
    private BigDecimal totalLiquidar;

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

    public BigDecimal getTotalReservas() {
        return totalReservas;
    }

    public void setTotalReservas(BigDecimal totalReservas) {
        this.totalReservas = totalReservas;
    }

    public int getCantClicks() {
        return cantClicks;
    }

    public void setCantClicks(int cantClicks) {
        this.cantClicks = cantClicks;
    }

    public BigDecimal getTotalClicks() {
        return totalClicks;
    }

    public void setTotalClicks(BigDecimal totalClicks) {
        this.totalClicks = totalClicks;
    }

    public BigDecimal getTotalLiquidar() {
        return totalLiquidar;
    }

    public void setTotalLiquidar(BigDecimal totalLiquidar) {
        this.totalLiquidar = totalLiquidar;
    }
}
