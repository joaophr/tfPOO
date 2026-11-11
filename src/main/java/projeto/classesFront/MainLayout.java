package projeto.classesFront;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.Anchor;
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

        Anchor title = new Anchor("/", "Gerenciador de eventos");
        title.getStyle()
                .set("margin", "2rem")
                .set("font-size", "2rem")
                .set("color", "inherit")
                .set("text-decoration", "none");

        SideNav nav = getSideNav();
        nav.getStyle()
                .set("margin", "var(--lumo-space-s)");

        Scroller scroller = new Scroller(nav);

        addToDrawer(scroller);
        addToNavbar(toggle, title);
    }

    private SideNav getSideNav() {
        SideNav nav = new SideNav();
        nav.addItem(new SideNavItem("Eventos", Eventos.class));
        nav.addItem(new SideNavItem("Vendas", Vendas.class));
        nav.addItem(new SideNavItem("Novo Evento", NovoEventoTela.class));
        nav.addItem(new SideNavItem("Nova Venda", NovaVendaTela.class));
        nav.addItem(new SideNavItem("Relatório", Relatorio.class));
        return nav;
    }
}

