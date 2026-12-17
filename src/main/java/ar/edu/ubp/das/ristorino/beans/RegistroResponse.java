package ar.edu.ubp.das.ristorino.beans;

// Respuesta del registro: número de cliente o motivo del rechazo
public class RegistroResponse {
    private Integer nroCliente;
    private String estado;
    private String motivo;

    public Integer getNroCliente() {
        return nroCliente;
    }

    public void setNroCliente(Integer nroCliente) {
        this.nroCliente = nroCliente;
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
