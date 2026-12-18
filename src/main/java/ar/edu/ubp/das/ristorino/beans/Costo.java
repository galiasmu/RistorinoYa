package ar.edu.ubp.das.ristorino.beans;

import java.math.BigDecimal;

// Bean de una tasa (fee): monto por reserva o por clic con su vigencia (Req 31)
public class Costo {
    private String tipoCosto;
    private String fechaIniVigencia;
    private String fechaFinVigencia;
    private BigDecimal monto;

    public String getTipoCosto() {
        return tipoCosto;
    }

    public void setTipoCosto(String tipoCosto) {
        this.tipoCosto = tipoCosto;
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

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }
}
