package ar.edu.ubp.das.ristorino.beans;

import jakarta.xml.bind.annotation.XmlRootElement;

// Datos para consultar disponibilidad: fecha, comensales y zona que manda la página de reserva
@XmlRootElement(name = "criteria")
public class DisponibilidadCriteria {
    private String fecha;
    private int cantAdultos;
    private int cantMenores;
    private Integer codZona;

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public int getCantAdultos() {
        return cantAdultos;
    }

    public void setCantAdultos(int cantAdultos) {
        this.cantAdultos = cantAdultos;
    }

    public int getCantMenores() {
        return cantMenores;
    }

    public void setCantMenores(int cantMenores) {
        this.cantMenores = cantMenores;
    }

    public Integer getCodZona() {
        return codZona;
    }

    public void setCodZona(Integer codZona) {
        this.codZona = codZona;
    }
}
