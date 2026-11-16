package projeto;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;

class SistemaEventosTest {
    private Evento evento(String id, int capacidade, int cota) {
        return new Evento(id, "Teste", "Descrição", LocalDate.now().plusDays(1),
                LocalTime.NOON, "Local", capacidade, new BigDecimal("100"), new BigDecimal("0.20"), cota);
    }

    private Venda venda(Evento evento, String id) {
        return new Venda(id, "Comprador", LocalDateTime.now(), evento);
    }

    @Test
    void carregaHistoricoEConsultaPolimorficamente() {
        var sistema = new SistemaEventos();
        assertEquals(5, sistema.listarEventos().size());
        assertEquals(290, sistema.listarEventos().stream().mapToInt(sistema::quantidadeVendida).sum());
        var evento = sistema.buscarEvento("E001");
        assertEquals(110, sistema.quantidadeVendida(evento));
        assertEquals(28, sistema.participantesEntradaAntecipada(evento));
        assertEquals("00000000001", sistema.listarIngressos(evento).getFirst().getCpfParticipante());
        assertEquals(60, sistema.quantidadeVendida(sistema.buscarEvento("E004")));
    }

    @Test
    void registraVendaMistaEImpedeAlteracaoPosterior() {
        var sistema = new SistemaEventos();
        var evento = evento("teste", 4, 1);
        sistema.cadastrarEvento(evento);
        var venda = venda(evento, "nova");
        venda.adicionarIngresso(new IngressoInteiro("a", "A", "00000000001", evento));
        venda.adicionarIngresso(new IngressoMeia("b", "B", "00000000002", evento, "Estudante"));
        venda.adicionarIngresso(new IngressoVip("c", "C", "00000000003", evento));
        venda.adicionarIngresso(new IngressoPromocional("d", "D", "00000000004", evento));
        sistema.registrarVenda(venda);
        assertEquals(0, new BigDecimal("380").compareTo(venda.calcularValorTotal()));
        assertEquals(100.0, sistema.ocupacao(evento));
        assertEquals(1, sistema.participantesEntradaAntecipada(evento));
        assertEquals(0, sistema.disponibilidadePromocional(evento));
        assertThrows(IllegalStateException.class, () -> venda.adicionarIngresso(
                new IngressoInteiro("e", "E", "00000000005", evento)));
        assertThrows(IllegalArgumentException.class, () -> sistema.registrarVenda(venda));
    }

    @Test
    void rejeitaVendaInteiraSemConsumirCapacidadeOuCota() {
        var sistema = new SistemaEventos();
        var evento = evento("teste", 3, 1);
        sistema.cadastrarEvento(evento);
        var venda = venda(evento, "nova");
        venda.adicionarIngresso(new IngressoPromocional("a", "A", "00000000001", evento));
        venda.adicionarIngresso(new IngressoPromocional("b", "B", "00000000002", evento));
        assertThrows(IllegalArgumentException.class, () -> sistema.registrarVenda(venda));
        assertEquals(3, sistema.disponibilidade(evento));
        assertEquals(1, sistema.disponibilidadePromocional(evento));
        assertTrue(sistema.listarVendas(evento).isEmpty());
        var pequeno = evento("pequeno", 1, 0);
        sistema.cadastrarEvento(pequeno);
        var excesso = venda(pequeno, "excesso");
        excesso.adicionarIngresso(new IngressoInteiro("a", "A", "00000000001", pequeno));
        excesso.adicionarIngresso(new IngressoInteiro("b", "B", "00000000002", pequeno));
        assertThrows(IllegalArgumentException.class, () -> sistema.registrarVenda(excesso));
        assertEquals(1, sistema.disponibilidade(pequeno));
    }

    @Test
    void validaIdentificadoresCpfJustificativaEEventoPassado() {
        var sistema = new SistemaEventos();
        var evento = evento("teste", 3, 1);
        sistema.cadastrarEvento(evento);
        assertThrows(IllegalArgumentException.class, () -> sistema.cadastrarEvento(evento));
        assertThrows(IllegalArgumentException.class, () -> new IngressoInteiro("a", "A", "123", evento));
        assertThrows(IllegalArgumentException.class, () -> new IngressoMeia("a", "A", "00000000001", evento, ""));
        var venda = venda(evento, "nova");
        assertThrows(IllegalArgumentException.class, () -> sistema.registrarVenda(venda));
        venda.adicionarIngresso(new IngressoInteiro("a", "A", "00000000001", evento));
        assertThrows(IllegalArgumentException.class, () -> venda.adicionarIngresso(
                new IngressoVip("b", "B", "00000000001", evento)));
        sistema.registrarVenda(venda);
        var repetida = venda(evento, "outra");
        repetida.adicionarIngresso(new IngressoInteiro("a", "A", "00000000002", evento));
        assertThrows(IllegalArgumentException.class, () -> sistema.registrarVenda(repetida));
        var passado = venda(sistema.buscarEvento("E004"), "passado");
        passado.adicionarIngresso(new IngressoInteiro("novo", "A", "00000000001", passado.getEvento()));
        assertThrows(IllegalArgumentException.class, () -> sistema.registrarVenda(passado));
    }
    @Test
    void consultaVendasSemExporColecaoMutavel() {
        var sistema = new SistemaEventos();
        var evento = evento("consulta", 2, 0);
        sistema.cadastrarEvento(evento);
        var venda = venda(evento, "consulta-venda");
        venda.adicionarIngresso(new IngressoInteiro("consulta-ingresso", "A", "00000000001", evento));
        sistema.registrarVenda(venda);

        assertSame(venda, sistema.buscarVenda("consulta-venda"));
        assertTrue(sistema.listarVendas().contains(venda));
        assertEquals(java.util.List.of(venda), sistema.listarVendas(evento));
        assertThrows(UnsupportedOperationException.class, () -> sistema.listarVendas().clear());
        assertThrows(IllegalArgumentException.class, () -> sistema.buscarVenda("inexistente"));
    }

    @Test
    void consultaRelatoriosFiltrosERanking() {
        var sistema = new SistemaEventos();
        var evento = evento("relatorio", 1000, 2);
        sistema.cadastrarEvento(evento);
        var venda = venda(evento, "relatorio-venda");
        venda.adicionarIngresso(new IngressoInteiro("relatorio-a", "A", "00000000001", evento));
        venda.adicionarIngresso(new IngressoVip("relatorio-b", "B", "00000000002", evento));
        sistema.registrarVenda(venda);

        assertEquals(0, new BigDecimal("250").compareTo(sistema.arrecadacao(evento)));
        assertEquals(0.2, sistema.ocupacao(evento), 0.00001);
        assertEquals(0, new BigDecimal("100").compareTo(sistema.arrecadacaoPorModalidade(evento).get("Inteiro")));
        assertEquals(0, new BigDecimal("150").compareTo(sistema.arrecadacaoPorModalidade(evento).get("Vip")));
        assertEquals(java.util.List.of("Inteiro", "Vip"), sistema.modalidadesMaisVendidas(evento));
        assertTrue(sistema.filtrarEventos(evento.getData(), evento.getData(), "local").contains(evento));
        assertFalse(sistema.filtrarEventos(null, null, "Outro local").contains(evento));
        assertThrows(IllegalArgumentException.class,
                () -> sistema.filtrarEventos(evento.getData().plusDays(1), evento.getData(), null));
        var ranking = sistema.rankingEventos();
        for (int i = 1; i < ranking.size(); i++) {
            assertTrue(sistema.quantidadeVendida(ranking.get(i - 1)) >= sistema.quantidadeVendida(ranking.get(i)));
        }
        var futuros = sistema.eventosFuturos();
        assertTrue(futuros.contains(evento));
        assertTrue(futuros.stream().noneMatch(Evento::isPassado));
        assertTrue(sistema.eventosPassados().stream().allMatch(Evento::isPassado));
        for (int i = 1; i < futuros.size(); i++) {
            assertFalse(futuros.get(i - 1).getData().atTime(futuros.get(i - 1).getHorarioInicio())
                    .isAfter(futuros.get(i).getData().atTime(futuros.get(i).getHorarioInicio())));
        }
    }
}
