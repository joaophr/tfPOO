package projeto;

import java.math.BigDecimal;

public abstract class Ingresso {
    private int id;
    private String nomeParticipante;
    private String cpfParticipante;
    private Evento evento;

    public Ingresso(int id, String nomeParticipante, String cpfParticipante, Evento evento) {
        this.id = id;
        this.nomeParticipante = nomeParticipante;
        this.cpfParticipante = cpfParticipante;
        this.evento = evento;
    }

    // --- Getters que faltavam ---

    public int getId() {
        return id;
    }

    public String getNomeParticipante() {
        return nomeParticipante;
    }

    public String getCpfParticipante() {
        return cpfParticipante;
    }

    public Evento getEvento() {
        return evento;
    }

    // --- Métodos Polimórficos Abstratos ---

    public abstract BigDecimal calcularPreco();
    public abstract boolean permiteEntradaAntecipada();
}