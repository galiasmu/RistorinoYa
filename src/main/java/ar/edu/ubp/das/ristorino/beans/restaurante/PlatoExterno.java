package ar.edu.ubp.das.ristorino.beans.restaurante;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

import java.math.BigDecimal;


//El menu que recibe el portal de los restaurantes
@XmlRootElement(name = "MenuResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class PlatoExterno {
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
