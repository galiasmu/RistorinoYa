package ar.edu.ubp.das.ristorino.beans;

// Bean de una regla del portal: código, nombre y valor (como el máximo de comensales, Req 30)
public class Regla {
    private String codRegla;
    private String nomRegla;
    private int valor;

    public String getCodRegla() {
        return codRegla;
    }

    public void setCodRegla(String codRegla) {
        this.codRegla = codRegla;
    }

    public String getNomRegla() {
        return nomRegla;
    }

    public void setNomRegla(String nomRegla) {
        this.nomRegla = nomRegla;
    }

    public int getValor() {
        return valor;
    }

    public void setValor(int valor) {
        this.valor = valor;
    }
}
