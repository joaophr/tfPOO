package projeto;

import java.math.BigDecimal;

public class IngressoMeia extends Ingresso
{
    private String justificativa;

    public IngressoMeia(int id, String nomeParticipante, String cpfParticipante, Evento evento, String justificativa) {
        super(id, nomeParticipante, cpfParticipante, evento);
        this.justificativa = justificativa;
    }

    public String getJustificativa()
    {
        return justificativa;
    }

    @Override
    public BigDecimal calcularPreco()
    {
        return getEvento().getPrecoBase().multiply(new BigDecimal("0.50"));
    }

    @Override
    public boolean permiteEntradaAntecipada()
    {
        return false;
    }
}
