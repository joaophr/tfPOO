package projeto;

import java.math.BigDecimal;

public abstract class Ingresso {
    private final String id;
    private String nomeParticipante;
    private String cpfParticipante;
    private Evento evento;

    public Ingresso(String id, String nomeParticipante, String cpfParticipante, Evento evento) {
        if (id == null || id.isBlank() || nomeParticipante == null || nomeParticipante.isBlank()
                || cpfParticipante == null || !cpfParticipante.matches("[0-9]{11}") || evento == null) {
            throw new IllegalArgumentException("Informe ID, nome, CPF com 11 dígitos e evento do ingresso.");
        }
        this.id = id;
        this.nomeParticipante = nomeParticipante;
        this.cpfParticipante = cpfParticipante;
        this.evento = evento;
    }

    // --- Getters que faltavam ---

    public String getId() {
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