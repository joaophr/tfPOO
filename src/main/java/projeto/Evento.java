package projeto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public class Evento {

    private final String id;
    private String titulo;
    private String descricao;
    private LocalDate data;
    private LocalTime horarioInicio;
    private String local;
    private int capacidadeMaxima;
    private BigDecimal precoBase;
    private int vendidos;
    private BigDecimal percentualDescontoPromocional;
    private int limiteIngressosPromocionais;

    public Evento(String id, String titulo, String descricao, LocalDate data,
                  LocalTime horarioInicio, String local, int capacidadeMaxima,
                  BigDecimal precoBase, BigDecimal percentualDescontoPromocional,
                  int limiteIngressosPromocionais) {
        if (id == null || id.isBlank() || titulo == null || titulo.isBlank()
                || descricao == null || data == null || horarioInicio == null
                || local == null || local.isBlank() || capacidadeMaxima <= 0
                || precoBase == null || precoBase.signum() < 0
                || percentualDescontoPromocional == null
                || percentualDescontoPromocional.signum() < 0
                || percentualDescontoPromocional.compareTo(BigDecimal.ONE) > 0
                || limiteIngressosPromocionais < 0 || limiteIngressosPromocionais > capacidadeMaxima) {
            throw new IllegalArgumentException("Dados do evento inválidos.");
        }
        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        this.data = data;
        this.horarioInicio = horarioInicio;
        this.local = local;
        this.capacidadeMaxima = capacidadeMaxima;
        this.precoBase = precoBase;
        this.percentualDescontoPromocional = percentualDescontoPromocional;
        this.limiteIngressosPromocionais = limiteIngressosPromocionais;
    }

    // --- Getters e Setters ---

    public String getId() {
        return id;
    }

    public int getVendidos() {
        return vendidos;
    }

    void adicionarVendidos(int quantidade) {
        vendidos += quantidade;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public LocalDate getData() {
        return data;
    }

    public LocalTime getHorarioInicio() {
        return horarioInicio;
    }

    public String getLocal() {
        return local;
    }

    public int getCapacidadeMaxima() {
        return capacidadeMaxima;
    }

    public BigDecimal getPrecoBase() {
        return precoBase;
    }

    public BigDecimal getPercentualDescontoPromocional() {
        return percentualDescontoPromocional;
    }

    public int getLimiteIngressosPromocionais() {
        return limiteIngressosPromocionais;
    }

    public boolean isPassado() {
        return data.atTime(horarioInicio).isBefore(java.time.LocalDateTime.now());
    }
}