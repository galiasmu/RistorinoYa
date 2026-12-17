package ar.edu.ubp.das.ristorino.beans;

import java.math.BigDecimal;

// Plato del menú (Req 44): lo devuelve GET /restaurantes/{nro}/menu (tabla platos_restaurantes)
public class Plato {
    private int nroPlato;
    private int nroRestaurante;
    private String nomPlato;
    private String descripcion;
    private BigDecimal precio;

    public int getNroRestaurante() {
        return nroRestaurante;
    }

    public void setNroRestaurante(int nroRestaurante) {
        this.nroRestaurante = nroRestaurante;
    }

    public int getNroPlato() {
        return nroPlato;
    }

    public void setNroPlato(int nroPlato) {
        this.nroPlato = nroPlato;
    }

    public String getNomPlato() {
        return nomPlato;
    }

    public void setNomPlato(String nomPlato) {
        this.nomPlato = nomPlato;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }


}
