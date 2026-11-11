package projeto.classesFront;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;

public class NovoEventoTela extends VerticalLayout {
    public NovoEventoTela() {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        H1 titulo = new H1("tfPOO");
        titulo.addClassName(LumoUtility.Margin.NONE);

        add(titulo);
    }
}
