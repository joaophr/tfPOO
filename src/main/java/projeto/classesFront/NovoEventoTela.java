package projeto.classesFront;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.vaadin.flow.router.Route;
import projeto.Evento;
import projeto.SistemaEventos;

import java.math.BigDecimal;

@Route("novo-evento")
public class NovoEventoTela extends VerticalLayout {

    public NovoEventoTela(SistemaEventos sistema) {
        TextField id = new TextField("ID");
        TextField titulo = new TextField("Título");
        TextField descricao = new TextField("Descrição");
        DatePicker data = new DatePicker("Data");
        TimePicker horario = new TimePicker("Horário de início");
        TextField local = new TextField("Local");
        IntegerField capacidade = new IntegerField("Capacidade máxima");
        BigDecimalField precoBase = new BigDecimalField("Preço base (R$)");
        IntegerField desconto = new IntegerField("Desconto promocional (%)");
        IntegerField limitePromo = new IntegerField("Limite de ingressos promocionais");

        FormLayout form = new FormLayout(id, titulo, descricao, data, horario, local,
                capacidade, precoBase, desconto, limitePromo);

        Button salvar = new Button("Cadastrar evento", e -> {
            if (capacidade.getValue() == null || desconto.getValue() == null || limitePromo.getValue() == null) {
                Notification.show("Preencha todos os campos.");
                return;
            }
            try {
                BigDecimal percentual = new BigDecimal(desconto.getValue()).divide(new BigDecimal("100"));

                Evento evento = new Evento(id.getValue(), titulo.getValue(), descricao.getValue(),
                        data.getValue(), horario.getValue(), local.getValue(), capacidade.getValue(),
                        precoBase.getValue(), percentual, limitePromo.getValue());
                sistema.cadastrarEvento(evento);

                Notification.show("Evento cadastrado!");
                id.clear();
                titulo.clear();
                descricao.clear();
                data.clear();
                horario.clear();
                local.clear();
                capacidade.clear();
                precoBase.clear();
                desconto.clear();
                limitePromo.clear();
            } catch (IllegalArgumentException erro) {
                Notification.show("Erro: " + erro.getMessage());
            }
        });

        add(new H1("Novo Evento"), form, salvar);
    }
}
