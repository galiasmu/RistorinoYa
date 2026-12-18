package ar.edu.ubp.das.ristorino.beans;

// Rango de fechas de las métricas: lo manda la pantalla de métricas (Req 29)
public class MetricaCriteria {
    private String fechaDesde;
    private String fechaHasta;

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
