package ar.edu.ubp.das.ristorino.beans.restaurante;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;

// Un plato del pedido. En SOAP viaja como <item> dentro de <items>.
@XmlAccessorType(XmlAccessType.FIELD)
public class ItemPedidoExterno {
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
