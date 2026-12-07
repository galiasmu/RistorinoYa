package ar.edu.ubp.das.ristorino.beans.restaurante;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

// Respuesta de obtenerRestaurante.
// El elemento XML <RestauranteResponse> y los nombres de los campos coinciden con el contrato del servicio del restaurante.
@XmlRootElement(name = "RestauranteResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class RestauranteExterno {
    private int nroRestaurante;
    private String razonSocial;
    private String cuit;
    private String descripcion;
    private String tonoComunicacion;
    private String platosEmblematicos;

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

    public String getCuit() {
        return cuit;
    }

    public void setCuit(String cuit) {
        this.cuit = cuit;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getTonoComunicacion() {
        return tonoComunicacion;
    }

    public void setTonoComunicacion(String tonoComunicacion) {
        this.tonoComunicacion = tonoComunicacion;
    }

    public String getPlatosEmblematicos() {
        return platosEmblematicos;
    }

    public void setPlatosEmblematicos(String platosEmblematicos) {
        this.platosEmblematicos = platosEmblematicos;
    }
}
