package ar.edu.ubp.das.ristorino.beans;

// Filtros de usuarios: texto y habilitado, para la búsqueda del admin
public class ClienteCriteria {
    private String texto;
    private Boolean habilitado;

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public Boolean getHabilitado() {
        return habilitado;
    }

    public void setHabilitado(Boolean habilitado) {
        this.habilitado = habilitado;
    }
}
