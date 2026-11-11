package projeto.classesFront;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.Layout;
import projeto.MainView;

@Layout
public class MainLayout extends AppLayout {
    public MainLayout() {
        DrawerToggle toggle = new DrawerToggle();

        H1 title = new H1("Gerenciador de Eventos");
        title.getStyle().set("font-size", "1.125rem").set("margin", "0");

        SideNav nav = getSideNav();
        nav.getStyle().set("margin", "var(--lumo-space-s)"); // <-- Variável corrigida

        Scroller scroller = new Scroller(nav);

        addToDrawer(scroller);
        addToNavbar(toggle, title);
    }

    private SideNav getSideNav() {
        SideNav nav = new SideNav();
        nav.addItem(new SideNavItem("Eventos", MainView.class));
        nav.addItem(new SideNavItem("Novo Evento", MainView.class));
        nav.addItem(new SideNavItem("Nova Venda", MainView.class));
        nav.addItem(new SideNavItem("Vendas", MainView.class));
        nav.addItem(new SideNavItem("Relatório", MainView.class));
        return nav;
    }
}

