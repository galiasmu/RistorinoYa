package ar.edu.ubp.das.ristorino.beans.restaurante;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

// Respuesta de obtenerSucursales (Req 45). turnos, zonas, tiposComidas, especialidades y estilos son JSON.
// El elemento XML <SucursalesResponse> y los nombres de los campos coinciden con el contrato del servicio del restaurante.
@XmlRootElement(name = "SucursalesResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class SucursalExterna {
    private int nroSucursal;
    private String nomSucursal;
    private String calle;
    private int nroCalle;
    private String barrio;
    private int nroLocalidad;
    private String nomLocalidad;
    private String nomProvincia;
    private String codPostal;
    private String telefonos;
    private int totalComensales;
    private int minTolerenciaReserva;
    private int nroCategoria;
    private String nomCategoria;
    private String turnos;
    private String zonas;
    private String tiposComidas;
    private String especialidades;
    private String estilos;

    public int getNroSucursal() {
        return nroSucursal;
    }

    public void setNroSucursal(int nroSucursal) {
        this.nroSucursal = nroSucursal;
    }

    public String getNomSucursal() {
        return nomSucursal;
    }

    public void setNomSucursal(String nomSucursal) {
        this.nomSucursal = nomSucursal;
    }

    public String getCalle() {
        return calle;
    }

    public void setCalle(String calle) {
        this.calle = calle;
    }

    public int getNroCalle() {
        return nroCalle;
    }

    public void setNroCalle(int nroCalle) {
        this.nroCalle = nroCalle;
    }

    public String getBarrio() {
        return barrio;
    }

    public void setBarrio(String barrio) {
        this.barrio = barrio;
    }

    public int getNroLocalidad() {
        return nroLocalidad;
    }

    public void setNroLocalidad(int nroLocalidad) {
        this.nroLocalidad = nroLocalidad;
    }

    public String getNomLocalidad() {
        return nomLocalidad;
    }

    public void setNomLocalidad(String nomLocalidad) {
        this.nomLocalidad = nomLocalidad;
    }

    public String getNomProvincia() {
        return nomProvincia;
    }

    public void setNomProvincia(String nomProvincia) {
        this.nomProvincia = nomProvincia;
    }

    public String getCodPostal() {
        return codPostal;
    }

    public void setCodPostal(String codPostal) {
        this.codPostal = codPostal;
    }

    public String getTelefonos() {
        return telefonos;
    }

    public void setTelefonos(String telefonos) {
        this.telefonos = telefonos;
    }

    public int getTotalComensales() {
        return totalComensales;
    }

    public void setTotalComensales(int totalComensales) {
        this.totalComensales = totalComensales;
    }

    public int getMinTolerenciaReserva() {
        return minTolerenciaReserva;
    }

    public void setMinTolerenciaReserva(int minTolerenciaReserva) {
        this.minTolerenciaReserva = minTolerenciaReserva;
    }

    public int getNroCategoria() {
        return nroCategoria;
    }

    public void setNroCategoria(int nroCategoria) {
        this.nroCategoria = nroCategoria;
    }

    public String getNomCategoria() {
        return nomCategoria;
    }

    public void setNomCategoria(String nomCategoria) {
        this.nomCategoria = nomCategoria;
    }

    public String getTurnos() {
        return turnos;
    }

    public void setTurnos(String turnos) {
        this.turnos = turnos;
    }

    public String getZonas() {
        return zonas;
    }

    public void setZonas(String zonas) {
        this.zonas = zonas;
    }

    public String getTiposComidas() {
        return tiposComidas;
    }

    public void setTiposComidas(String tiposComidas) {
        this.tiposComidas = tiposComidas;
    }

    public String getEspecialidades() {
        return especialidades;
    }

    public void setEspecialidades(String especialidades) {
        this.especialidades = especialidades;
    }

    public String getEstilos() {
        return estilos;
    }

    public void setEstilos(String estilos) {
        this.estilos = estilos;
    }
}
