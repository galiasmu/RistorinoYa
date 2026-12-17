package ar.edu.ubp.das.ristorino.beans;

import java.math.BigDecimal;

// Resultado de confirmar, modificar o cancelar un pedido. estado: CONFIRMADO | MODIFICADO | CANCELADO | RECHAZADO.
public class PedidoResponse {
    private Integer nroPedido;
    private String codPedidoSucursal;
    private String estado;
    private String motivo;
    private int nroRestaurante;
    private int nroSucursal;
    private String fechaRetiro;
    private String horaRetiro;
    private BigDecimal importeTotal;

    public Integer getNroPedido() {
        return nroPedido;
    }

    public void setNroPedido(Integer nroPedido) {
        this.nroPedido = nroPedido;
    }

    public String getCodPedidoSucursal() {
        return codPedidoSucursal;
    }

    public void setCodPedidoSucursal(String codPedidoSucursal) {
        this.codPedidoSucursal = codPedidoSucursal;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public int getNroRestaurante() {
        return nroRestaurante;
    }

    public void setNroRestaurante(int nroRestaurante) {
        this.nroRestaurante = nroRestaurante;
    }

    public int getNroSucursal() {
        return nroSucursal;
    }

    public void setNroSucursal(int nroSucursal) {
        this.nroSucursal = nroSucursal;
    }

    public String getFechaRetiro() {
        return fechaRetiro;
    }

    public void setFechaRetiro(String fechaRetiro) {
        this.fechaRetiro = fechaRetiro;
    }

    public String getHoraRetiro() {
        return horaRetiro;
    }

    public void setHoraRetiro(String horaRetiro) {
        this.horaRetiro = horaRetiro;
    }

    public BigDecimal getImporteTotal() {
        return importeTotal;
    }

    public void setImporteTotal(BigDecimal importeTotal) {
        this.importeTotal = importeTotal;
    }
}
