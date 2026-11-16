package projeto.classesFront;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import projeto.Evento;
import projeto.SistemaEventos;

@Route("eventos")
public class Eventos extends VerticalLayout {
    public Eventos(SistemaEventos sistema) {
            setSizeFull();

            Grid<Evento> grid = new Grid<>();
            grid.addColumn(Evento::getId).setHeader("ID");
            grid.addColumn(Evento::getTitulo).setHeader("Título");
            grid.addColumn(Evento::getData).setHeader("Data");
            grid.addColumn(Evento::getLocal).setHeader("Local");
            grid.addColumn(sistema::disponibilidade).setHeader("Disponíveis");
            grid.addColumn(sistema::arrecadacao).setHeader("Arrecadação");

            grid.setItems(sistema.listarEventos());

        add(new H1("Eventos"));
    }
}
