package projeto.classesFront;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import projeto.Evento;
import projeto.Ingresso;
import projeto.SistemaEventos;
import projeto.Venda;

import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Route("nova-venda")
public class NovaVendaTela extends VerticalLayout {

    private List<Ingresso> ingressos = new ArrayList<>();
    private int contador = 0;

    public NovaVendaTela(SistemaEventos sistema) {
        ComboBox<Evento> comboEvento = new ComboBox<>("Evento");
        comboEvento.setItems(sistema.eventosFuturos());
        comboEvento.setItemLabelGenerator(Evento::getTitulo);
        comboEvento.setWidth("300px");

        TextField comprador = new TextField("Nome do comprador");

        TextField nome = new TextField("Nome do participante");
        TextField cpf = new TextField("CPF (11 dígitos)");
        Select<String> modalidade = new Select<>();
        modalidade.setLabel("Modalidade");
        modalidade.setItems("INTEIRA", "MEIA_ENTRADA", "VIP", "PROMOCIONAL");
        modalidade.setValue("INTEIRA");
        TextField justificativa = new TextField("Justificativa (meia)");

        Grid<Ingresso> grid = new Grid<>();
        grid.addColumn(ingresso -> sistema.modalidade(ingresso)).setHeader("Modalidade");
        grid.addColumn(Ingresso::getNomeParticipante).setHeader("Participante");
        grid.addColumn(Ingresso::getCpfParticipante).setHeader("CPF");
        grid.addColumn(ingresso -> "R$ " + ingresso.calcularPreco().setScale(2, RoundingMode.HALF_UP)).setHeader("Preço");

        comboEvento.addValueChangeListener(e -> {
            ingressos.clear();
            grid.setItems(ingressos);
        });

        Button adicionar = new Button("Adicionar ingresso", e -> {
            if (comboEvento.getValue() == null) {
                Notification.show("Escolha um evento primeiro.");
                return;
            }
            try {
                contador++;
                String idIngresso = "I" + System.currentTimeMillis() + "-" + contador;
                Ingresso ingresso = sistema.criarIngresso(idIngresso, modalidade.getValue(), nome.getValue(),
                        cpf.getValue(), comboEvento.getValue(), justificativa.getValue());
                ingressos.add(ingresso);
                grid.setItems(ingressos);
                nome.clear();
                cpf.clear();
                justificativa.clear();
            } catch (IllegalArgumentException erro) {
                Notification.show("Erro: " + erro.getMessage());
            }
        });

        Button remover = new Button("Remover selecionado", e -> {
            Ingresso selecionado = grid.asSingleSelect().getValue();
            if (selecionado != null) {
                ingressos.remove(selecionado);
                grid.setItems(ingressos);
            }
        });

        Button finalizar = new Button("Finalizar venda", e -> {
            if (comboEvento.getValue() == null) {
                Notification.show("Escolha um evento primeiro.");
                return;
            }
            try {
                String idVenda = "V" + System.currentTimeMillis();
                Venda venda = new Venda(idVenda, comprador.getValue(), LocalDateTime.now(), comboEvento.getValue());
                for (Ingresso ingresso : ingressos) {
                    venda.adicionarIngresso(ingresso);
                }
                sistema.registrarVenda(venda);

                Notification.show("Venda registrada! Total: R$ "
                        + venda.calcularValorTotal().setScale(2, RoundingMode.HALF_UP));
                ingressos.clear();
                grid.setItems(ingressos);
                comprador.clear();
            } catch (IllegalArgumentException erro) {
                Notification.show("Venda não registrada: " + erro.getMessage());
            }
        });

        HorizontalLayout linhaIngresso = new HorizontalLayout(nome, cpf, modalidade, justificativa, adicionar);
        linhaIngresso.setAlignItems(Alignment.BASELINE);

        add(new H1("Nova Venda"), comboEvento, comprador,
                new H3("Ingressos"), linhaIngresso, grid,
                new HorizontalLayout(remover, finalizar));
    }
}
