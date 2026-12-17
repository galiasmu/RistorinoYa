package ar.edu.ubp.das.ristorino.beans;

// Bean de un estado de reserva: para el filtro de Mis reservas
public class EstadoReserva {
    private int codEstado;
    private String estado;

    public int getCodEstado() {
        return codEstado;
    }

    public void setCodEstado(int codEstado) {
        this.codEstado = codEstado;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
