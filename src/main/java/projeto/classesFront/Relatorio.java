package projeto.classesFront;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;

@Route("relatorio")
public class Relatorio extends VerticalLayout {
    public Relatorio() {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        H1 titulo = new H1("Relatório");
        titulo.addClassName(LumoUtility.Margin.NONE);

        add(titulo);
    }
}
