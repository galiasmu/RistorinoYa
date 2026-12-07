package ar.edu.ubp.das.ristorino.beans.restaurante;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.math.BigDecimal;

// Respuesta de obtenerContenidos (Req 46).
// El elemento XML <ContenidosResponse> y los nombres de los campos coinciden con el contrato del servicio del restaurante.
@XmlRootElement(name = "ContenidosResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class ContenidoExterno {
    private int nroContenido;
    private Integer nroSucursal;
    private String nomSucursal;
    private String contenidoAPublicar;
    private String imagenAPublicar;
    private BigDecimal costoClick;

    public int getNroContenido() {
        return nroContenido;
    }

    public void setNroContenido(int nroContenido) {
        this.nroContenido = nroContenido;
    }

    public Integer getNroSucursal() {
        return nroSucursal;
    }

    public void setNroSucursal(Integer nroSucursal) {
        this.nroSucursal = nroSucursal;
    }

    public String getNomSucursal() {
        return nomSucursal;
    }

    public void setNomSucursal(String nomSucursal) {
        this.nomSucursal = nomSucursal;
    }

    public String getContenidoAPublicar() {
        return contenidoAPublicar;
    }

    public void setContenidoAPublicar(String contenidoAPublicar) {
        this.contenidoAPublicar = contenidoAPublicar;
    }

    public String getImagenAPublicar() {
        return imagenAPublicar;
    }

    public void setImagenAPublicar(String imagenAPublicar) {
        this.imagenAPublicar = imagenAPublicar;
    }

    public BigDecimal getCostoClick() {
        return costoClick;
    }

    public void setCostoClick(BigDecimal costoClick) {
        this.costoClick = costoClick;
    }
}
