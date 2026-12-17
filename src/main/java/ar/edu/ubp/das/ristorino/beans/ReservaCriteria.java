package ar.edu.ubp.das.ristorino.beans;

// Filtros de Mis reservas: estado y rango de fechas (también para los pedidos)
public class ReservaCriteria {
    private Integer codEstado;
    private String fechaDesde;
    private String fechaHasta;

    public Integer getCodEstado() {
        return codEstado;
    }

    public void setCodEstado(Integer codEstado) {
        this.codEstado = codEstado;
    }

    public String getFechaDesde() {
        return fechaDesde;
    }

    public void setFechaDesde(String fechaDesde) {
        this.fechaDesde = fechaDesde;
    }

    public String getFechaHasta() {
        return fechaHasta;
    }

    public void setFechaHasta(String fechaHasta) {
        this.fechaHasta = fechaHasta;
    }
}
