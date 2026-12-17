package ar.edu.ubp.das.ristorino.beans;

// Una reseña para la ficha del restaurante (Req 22)
public class Resena {
    private int nroResena;
    private String cliente;
    private int puntaje;
    private String comentario;
    private String fecha;

    public int getNroResena() {
        return nroResena;
    }

    public void setNroResena(int nroResena) {
        this.nroResena = nroResena;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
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

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }
}
