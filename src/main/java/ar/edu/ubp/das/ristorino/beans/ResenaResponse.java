package ar.edu.ubp.das.ristorino.beans;

// Resultado de registrar una reseña: lo devuelve POST /resenas
// estado: REGISTRADA | RECHAZADA
public class ResenaResponse {
    private Integer nroResena;
    private Integer nroRestaurante;
    private String estado;
    private String motivo;

    public Integer getNroResena() {
        return nroResena;
    }

    public void setNroResena(Integer nroResena) {
        this.nroResena = nroResena;
    }

    public Integer getNroRestaurante() {
        return nroRestaurante;
    }

    public void setNroRestaurante(Integer nroRestaurante) {
        this.nroRestaurante = nroRestaurante;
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
