package projeto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class Evento {
    int id;
    String title;
    String desc;
    LocalDate data;
    LocalTime inicio;
    String Local;
    int capacidade_max;
    BigDecimal preco;
    List<Venda> vendas;


    public LocalDateTime get_inicio(LocalDate data, LocalTime inicio){
        return LocalDateTime.of(data, inicio);
    }
}
