package projeto.classesFront;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import projeto.Evento;
import projeto.SistemaEventos;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

@Route("relatorio")
public class Relatorio extends VerticalLayout {

    public Relatorio(SistemaEventos sistema) {
        setSizeFull();

        Grid<Evento> ranking = new Grid<>();
        ranking.addColumn(Evento::getTitulo).setHeader("Evento");
        ranking.addColumn(evento -> sistema.quantidadeVendida(evento)).setHeader("Ingressos vendidos");
        ranking.addColumn(evento -> "R$ " + sistema.arrecadacao(evento).setScale(2, RoundingMode.HALF_UP)).setHeader("Arrecadação");
        ranking.addColumn(evento -> String.format("%.1f", sistema.ocupacao(evento)) + "%").setHeader("Ocupação");
        ranking.addColumn(evento -> sistema.participantesEntradaAntecipada(evento)).setHeader("Entrada antecipada");
        ranking.addColumn(evento -> String.join(", ", sistema.modalidadesMaisVendidas(evento))).setHeader("Modalidade mais vendida");
        ranking.setItems(sistema.rankingEventos());

        ComboBox<Evento> comboEvento = new ComboBox<>("Evento");
        comboEvento.setItems(sistema.listarEventos());
        comboEvento.setItemLabelGenerator(Evento::getTitulo);
        comboEvento.setWidth("300px");

        VerticalLayout porModalidade = new VerticalLayout();

        comboEvento.addValueChangeListener(e -> {
            porModalidade.removeAll();
            if (e.getValue() == null) {
                return;
            }
            Map<String, BigDecimal> valores = sistema.arrecadacaoPorModalidade(e.getValue());
            if (valores.isEmpty()) {
                porModalidade.add(new Paragraph("Nenhum ingresso vendido."));
            }
            for (String modalidade : valores.keySet()) {
                porModalidade.add(new Paragraph(modalidade + ": R$ "
                        + valores.get(modalidade).setScale(2, RoundingMode.HALF_UP)));
            }
        });

        add(new H1("Relatório"),
                new H3("Ranking de eventos por ingressos vendidos"), ranking,
                new H3("Arrecadação por modalidade"), comboEvento, porModalidade);
    }
}
