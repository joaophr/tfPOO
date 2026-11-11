package projeto;

import java.math.BigDecimal;

public class IngressoInteiro extends Ingresso
{
    public IngressoInteiro(String id, String nomeParticipante, String cpfParticipante, Evento evento) {
        super(id, nomeParticipante, cpfParticipante, evento);
    }

    @Override
    public BigDecimal calcularPreco()
    {
        return getEvento().getPrecoBase();
    }

    @Override
    public boolean permiteEntradaAntecipada()
    {
        return false;
    }
}
