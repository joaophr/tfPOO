package projeto;

import java.math.BigDecimal;

public abstract class Ingresso {
    abstract BigDecimal calcularPreco(BigDecimal preco);
    abstract boolean permiteEntradaAntecipada();
}
