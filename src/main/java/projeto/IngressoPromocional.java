package projeto;

import java.math.BigDecimal;

public class IngressoPromocional extends Ingresso
{
    public IngressoPromocional (String id, String nome, String cpf, Evento evento)
    {
        super(id, nome, cpf, evento);
    }

    @Override
    public BigDecimal calcularPreco()
    {
        return getEvento().getPrecoBase().subtract(getEvento().getPrecoBase().multiply(getEvento().getPercentualDescontoPromocional()));
    }


    @Override
    public boolean permiteEntradaAntecipada()
    {
        return false;
    }
}
