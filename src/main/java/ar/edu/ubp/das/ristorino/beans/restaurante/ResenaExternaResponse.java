package ar.edu.ubp.das.ristorino.beans.restaurante;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

// Respuesta de registrarResena. estado: REGISTRADA | RECHAZADA.
@XmlRootElement(name = "ResenaResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class ResenaExternaResponse {
    private Integer nroResena;
    private String estado;
    private String motivo;

    public Integer getNroResena() {
        return nroResena;
    }

    public void setNroResena(Integer nroResena) {
        this.nroResena = nroResena;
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
}
