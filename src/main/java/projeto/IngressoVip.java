package projeto;

import java.math.BigDecimal;

public class IngressoVip extends Ingresso
{

    public IngressoVip(String id, String nomeParticipante, String cpfParticipante, Evento evento) {
        super(id, nomeParticipante, cpfParticipante, evento);
    }

    @Override
    public BigDecimal calcularPreco()
    {
        return getEvento().getPrecoBase().multiply(new BigDecimal("1.50"));
    }

    @Override
    public boolean permiteEntradaAntecipada()
    {
        return true;
    }
}
