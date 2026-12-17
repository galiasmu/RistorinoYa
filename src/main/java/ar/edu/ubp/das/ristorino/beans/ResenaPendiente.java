package ar.edu.ubp.das.ristorino.beans;

// Reseña que todavía no se informó al restaurante (Req 47)
public class ResenaPendiente {
    private int nroResena;
    private String codReservaSucursal;
    private String codPedidoSucursal;
    private int puntaje;
    private String comentario;
    private String fechaHoraRegistro;
    private String apellido;
    private String nombre;
    private String correo;

    public int getNroResena() {
        return nroResena;
    }

    public void setNroResena(int nroResena) {
        this.nroResena = nroResena;
    }

    public String getCodReservaSucursal() {
        return codReservaSucursal;
    }

    public void setCodReservaSucursal(String codReservaSucursal) {
        this.codReservaSucursal = codReservaSucursal;
    }

    public String getCodPedidoSucursal() {
        return codPedidoSucursal;
    }

    public void setCodPedidoSucursal(String codPedidoSucursal) {
        this.codPedidoSucursal = codPedidoSucursal;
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

    public String getFechaHoraRegistro() {
        return fechaHoraRegistro;
    }

    public void setFechaHoraRegistro(String fechaHoraRegistro) {
        this.fechaHoraRegistro = fechaHoraRegistro;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }
}
