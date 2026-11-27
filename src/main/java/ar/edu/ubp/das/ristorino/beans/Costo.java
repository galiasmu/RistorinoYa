package ar.edu.ubp.das.ristorino.beans;

import java.math.BigDecimal;

public class Costo {
    private String tipoCosto;
    private BigDecimal monto;

    public String getTipoCosto() {
        return tipoCosto;
    }

    public void setTipoCosto(String tipoCosto) {
        this.tipoCosto = tipoCosto;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }
}
