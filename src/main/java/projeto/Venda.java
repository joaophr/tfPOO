package projeto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Venda {

    private String id;
    private String nomeComprador;
    private LocalDateTime dataHora;
    private Evento evento;

    private List<Ingresso> ingressos;

    public Venda(String id, String nomeComprador, LocalDateTime dataHora, Evento evento) {
        this.id = id;
        this.nomeComprador = nomeComprador;
        this.dataHora = dataHora;
        this.evento = evento;
        this.ingressos = new ArrayList<>();
    }

    // --- Métodos Principais de Regra de Negócio ---

    public void adicionarIngresso(Ingresso ingresso) {
        if (ingresso == null) {
            throw new IllegalArgumentException("Ingresso não pode ser nulo.");
        }

        // Valida se o CPF já existe nesta venda
        boolean cpfDuplicado = ingressos.stream()
                .anyMatch(i -> i.getCpfParticipante().equals(ingresso.getCpfParticipante()));

        if (cpfDuplicado) {
            throw new IllegalArgumentException("O mesmo CPF não pode ser utilizado em mais de um ingresso na mesma venda.");
        }

        this.ingressos.add(ingresso);
    }

    public BigDecimal calcularValorTotal() {
        return ingressos.stream()
                .map(Ingresso::calcularPreco)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // --- Getters ---

    public String getId() {
        return id;
    }

    public String getNomeComprador() {
        return nomeComprador;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public Evento getEvento() {
        return evento;
    }

    public List<Ingresso> getIngressos() {
        return Collections.unmodifiableList(ingressos);
    }
}