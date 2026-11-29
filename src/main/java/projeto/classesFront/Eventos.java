package projeto.classesFront;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import projeto.Evento;
import projeto.SistemaEventos;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Route("eventos")
public class Eventos extends VerticalLayout {

    private SistemaEventos sistema;
    private Grid<Evento> grid = new Grid<>();
    private VerticalLayout detalhes = new VerticalLayout();

    public Eventos(SistemaEventos sistema) {
        this.sistema = sistema;
        setSizeFull();

        Button botaoTodos = new Button("Todos", e -> grid.setItems(sistema.listarEventos()));
        Button botaoFuturos = new Button("Futuros", e -> grid.setItems(sistema.eventosFuturos()));
        Button botaoPassados = new Button("Já realizados", e -> grid.setItems(sistema.eventosPassados()));
        HorizontalLayout botoes = new HorizontalLayout(botaoTodos, botaoFuturos, botaoPassados);

        DatePicker inicio = new DatePicker("De");
        DatePicker fim = new DatePicker("Até");
        TextField local = new TextField("Local");
        Button botaoFiltrar = new Button("Filtrar", e -> {
            try {
                grid.setItems(sistema.filtrarEventos(inicio.getValue(), fim.getValue(), local.getValue()));
            } catch (IllegalArgumentException erro) {
                Notification.show(erro.getMessage());
            }
        });
        HorizontalLayout filtro = new HorizontalLayout(inicio, fim, local, botaoFiltrar);
        filtro.setAlignItems(Alignment.BASELINE);

        grid.addColumn(Evento::getId).setHeader("ID");
        grid.addColumn(Evento::getTitulo).setHeader("Título");
        grid.addColumn(Evento::getData).setHeader("Data");
        grid.addColumn(Evento::getHorarioInicio).setHeader("Início");
        grid.addColumn(Evento::getLocal).setHeader("Local");
        grid.addColumn(evento -> sistema.disponibilidade(evento)).setHeader("Disponíveis");
        grid.setItems(sistema.listarEventos());

        grid.asSingleSelect().addValueChangeListener(e -> mostrarDetalhes(e.getValue()));

        add(new H1("Eventos"), botoes, filtro, grid, detalhes);
    }

    private void mostrarDetalhes(Evento evento) {
        detalhes.removeAll();
        if (evento == null) {
            return;
        }

        String situacao;
        if (evento.isPassado()) {
            situacao = "Já realizado";
        } else {
            situacao = "Futuro";
        }

        int descontoPorcento = evento.getPercentualDescontoPromocional().multiply(new BigDecimal("100")).intValue();

        detalhes.add(new H3(evento.getTitulo()));
        detalhes.add(new Paragraph("Descrição: " + evento.getDescricao()));
        detalhes.add(new Paragraph("Data: " + evento.getData() + " às " + evento.getHorarioInicio() + " - " + evento.getLocal()));
        detalhes.add(new Paragraph("Situação: " + situacao));
        detalhes.add(new Paragraph("Preço base: R$ " + evento.getPrecoBase().setScale(2, RoundingMode.HALF_UP)));
        detalhes.add(new Paragraph("Promocional: " + descontoPorcento + "% de desconto, limite de "
                + evento.getLimiteIngressosPromocionais() + " ingressos"));
        detalhes.add(new Paragraph("Capacidade: " + evento.getCapacidadeMaxima()
                + " | Vendidos: " + sistema.quantidadeVendida(evento)
                + " | Disponíveis: " + sistema.disponibilidade(evento)
                + " | Promocionais disponíveis: " + sistema.disponibilidadePromocional(evento)));
        detalhes.add(new Paragraph("Arrecadação: R$ " + sistema.arrecadacao(evento).setScale(2, RoundingMode.HALF_UP)));
        detalhes.add(new Paragraph("Ocupação: " + String.format("%.1f", sistema.ocupacao(evento)) + "%"));
    }
}
