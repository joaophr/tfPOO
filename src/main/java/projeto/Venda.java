package projeto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

public class Venda {

    private String id;
    private String nomeComprador;
    private LocalDateTime dataHora;
    private Evento evento;

    private final List<Ingresso> ingressos;
    private boolean registrada;

    public Venda(String id, String nomeComprador, LocalDateTime dataHora, Evento evento) {
        if (id == null || id.isBlank() || nomeComprador == null || nomeComprador.isBlank()
                || dataHora == null || evento == null) {
            throw new IllegalArgumentException("Informe ID, comprador, data/hora e evento da venda.");
        }
        this.id = id;
        this.nomeComprador = nomeComprador;
        this.dataHora = dataHora;
        this.evento = evento;
        this.ingressos = new LinkedList<>();
    }

    // --- Métodos Principais de Regra de Negócio ---

    public void adicionarIngresso(Ingresso ingresso) {
        if (registrada) {
            throw new IllegalStateException("Uma venda registrada não pode ser alterada.");
        }
        if (ingresso != null && (ingresso.getEvento() != evento
                || ingressos.stream().anyMatch(i -> i.getId().equals(ingresso.getId())))) {
            throw new IllegalArgumentException("Evento diferente ou identificador de ingresso repetido.");
        }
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

    public void marcarRegistrada() {
        registrada = true;
    }

    public BigDecimal calcularValorTotal() {
        return ingressos.stream()
                .map(Ingresso::calcularPreco)
                .reduce(BigDecimal.ZERO, BigDecimal::add); // começa em zero e vai adicionando os valores de acordo com a operação do add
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