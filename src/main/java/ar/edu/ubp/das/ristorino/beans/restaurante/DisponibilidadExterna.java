package ar.edu.ubp.das.ristorino.beans.restaurante;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

// Respuesta de consultarDisponibilidad (Req 37).
// El elemento XML <DisponibilidadesResponse> y los nombres de los campos coinciden con el contrato del servicio del restaurante.
@XmlRootElement(name = "DisponibilidadesResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class DisponibilidadExterna {
    private int nroSucursal;
    private int codZona;
    private String nomZona;
    private String fecha;
    private String horaDesde;
    private String horaHasta;
    private int cantComensales;
    private int lugaresLibres;
    private boolean permiteMenores;
    private boolean disponible;

    public int getNroSucursal() {
        return nroSucursal;
    }

    public void setNroSucursal(int nroSucursal) {
        this.nroSucursal = nroSucursal;
    }

    public int getCodZona() {
        return codZona;
    }

    public void setCodZona(int codZona) {
        this.codZona = codZona;
    }

    public String getNomZona() {
        return nomZona;
    }

    public void setNomZona(String nomZona) {
        this.nomZona = nomZona;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getHoraDesde() {
        return horaDesde;
    }

    public void setHoraDesde(String horaDesde) {
        this.horaDesde = horaDesde;
    }

    public String getHoraHasta() {
        return horaHasta;
    }

    public void setHoraHasta(String horaHasta) {
        this.horaHasta = horaHasta;
    }

    public int getCantComensales() {
        return cantComensales;
    }

    public void setCantComensales(int cantComensales) {
        this.cantComensales = cantComensales;
    }

    public int getLugaresLibres() {
        return lugaresLibres;
    }

    public void setLugaresLibres(int lugaresLibres) {
        this.lugaresLibres = lugaresLibres;
    }

    public boolean isPermiteMenores() {
        return permiteMenores;
    }

    public void setPermiteMenores(boolean permiteMenores) {
        this.permiteMenores = permiteMenores;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }
}
