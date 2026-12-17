package ar.edu.ubp.das.ristorino.beans;

// Reseña de una reserva o de un pedido concretado (viene nroReserva o nroPedido)
public class ResenaRequest {
    private Integer nroReserva;
    private Integer nroPedido;
    private int puntaje;
    private String comentario;

    public Integer getNroReserva() {
        return nroReserva;
    }

    public void setNroReserva(Integer nroReserva) {
        this.nroReserva = nroReserva;
    }

    public Integer getNroPedido() {
        return nroPedido;
    }

    public void setNroPedido(Integer nroPedido) {
        this.nroPedido = nroPedido;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public void setPuntaje(int puntaje) {
        this.puntaje = puntaje;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }
}
