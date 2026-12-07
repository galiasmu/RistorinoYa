package ar.edu.ubp.das.ristorino.beans.restaurante;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

// Respuesta de registrarClickContenido. estado: REGISTRADO | RECHAZADO.
// El elemento XML <ClicResponse> y los nombres de los campos coinciden con el contrato del servicio del restaurante.
@XmlRootElement(name = "ClicResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class ClickExternoResponse {
    private Integer nroClick;
    private int nroContenido;
    private String estado;
    private String motivo;

    public Integer getNroClick() {
        return nroClick;
    }

    public void setNroClick(Integer nroClick) {
        this.nroClick = nroClick;
    }

    public int getNroContenido() {
        return nroContenido;
    }

    public void setNroContenido(int nroContenido) {
        this.nroContenido = nroContenido;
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
