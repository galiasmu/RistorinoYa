package ar.edu.ubp.das.ristorino.beans;

// Un plato del pedido: número, cantidad y observaciones (va dentro de PedidoRequest)
public class ItemPedido {
    private int nroPlato;
    private int cantidad;
    private String observaciones;

    public int getNroPlato() {
        return nroPlato;
    }

    public void setNroPlato(int nroPlato) {
        this.nroPlato = nroPlato;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
