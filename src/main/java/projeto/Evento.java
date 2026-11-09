package projeto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public class Evento {

    private int id;
    private String titulo;
    private String descricao;
    private LocalDate data;
    private LocalTime horarioInicio;
    private String local;
    private int capacidadeMaxima;
    private BigDecimal precoBase;

    // Regras configuráveis da modalidade Promocional por evento
    private BigDecimal percentualDescontoPromocional; // Ex: 0.20 para 20%
    private int limiteIngressosPromocionais;

    public Evento(int id, String titulo, String descricao, LocalDate data,
                  LocalTime horarioInicio, String local, int capacidadeMaxima,
                  BigDecimal precoBase, BigDecimal percentualDescontoPromocional,
                  int limiteIngressosPromocionais) {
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

    public int getId() {
        return id;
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
        return this.data.isBefore(LocalDate.now());
    }
}