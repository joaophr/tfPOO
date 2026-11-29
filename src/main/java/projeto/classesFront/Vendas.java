package projeto.classesFront;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import projeto.Evento;
import projeto.Ingresso;
import projeto.IngressoMeia;
import projeto.SistemaEventos;
import projeto.Venda;

import java.math.RoundingMode;

@Route("vendas")
public class Vendas extends VerticalLayout {

    public Vendas(SistemaEventos sistema) {
        setSizeFull();

        ComboBox<Evento> comboEvento = new ComboBox<>("Evento");
        comboEvento.setItems(sistema.listarEventos());
        comboEvento.setItemLabelGenerator(Evento::getTitulo);
        comboEvento.setWidth("300px");

        Grid<Venda> gridVendas = new Grid<>();
        gridVendas.addColumn(Venda::getId).setHeader("ID");
        gridVendas.addColumn(Venda::getNomeComprador).setHeader("Comprador");
        gridVendas.addColumn(Venda::getDataHora).setHeader("Data/hora");
        gridVendas.addColumn(venda -> venda.getIngressos().size()).setHeader("Qtd. ingressos");
        gridVendas.addColumn(venda -> "R$ " + venda.calcularValorTotal().setScale(2, RoundingMode.HALF_UP)).setHeader("Total");

        Grid<Ingresso> gridIngressos = new Grid<>();
        gridIngressos.addColumn(Ingresso::getId).setHeader("ID");
        gridIngressos.addColumn(ingresso -> sistema.modalidade(ingresso)).setHeader("Modalidade");
        gridIngressos.addColumn(Ingresso::getNomeParticipante).setHeader("Participante");
        gridIngressos.addColumn(Ingresso::getCpfParticipante).setHeader("CPF");
        gridIngressos.addColumn(ingresso -> "R$ " + ingresso.calcularPreco().setScale(2, RoundingMode.HALF_UP)).setHeader("Preço");
        gridIngressos.addColumn(ingresso -> {
            if (ingresso.permiteEntradaAntecipada()) {
                return "Sim";
            } else {
                return "Não";
            }
        }).setHeader("Entrada antecipada");
        gridIngressos.addColumn(ingresso -> {
            if (ingresso instanceof IngressoMeia) {
                return ((IngressoMeia) ingresso).getJustificativa();
            } else {
                return "";
            }
        }).setHeader("Justificativa");

        comboEvento.addValueChangeListener(e -> {
            gridIngressos.setItems();
            if (e.getValue() != null) {
                gridVendas.setItems(sistema.listarVendas(e.getValue()));
            } else {
                gridVendas.setItems();
            }
        });

        gridVendas.asSingleSelect().addValueChangeListener(e -> {
            if (e.getValue() != null) {
                gridIngressos.setItems(e.getValue().getIngressos());
            } else {
                gridIngressos.setItems();
            }
        });

        add(new H1("Vendas"), comboEvento, gridVendas, new H3("Ingressos da venda selecionada"), gridIngressos);
    }
}
