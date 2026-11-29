package projeto;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SistemaEventos {
    private Map<String, Evento> eventos = new LinkedHashMap<>();
    private Map<String, Venda> vendas = new LinkedHashMap<>();

    public SistemaEventos() {
        carregarDados();
    }

    public void cadastrarEvento(Evento evento) {
        if (evento == null || eventos.containsKey(evento.getId())) {
            throw new IllegalArgumentException("Evento nulo ou identificador já cadastrado.");
        }
        eventos.put(evento.getId(), evento);
    }

    public Evento buscarEvento(String id) {
        Evento evento = eventos.get(id);
        if (evento == null) throw new IllegalArgumentException("Evento não encontrado: " + id);
        return evento;
    }

    public List<Evento> listarEventos() {
        return List.copyOf(eventos.values());
    }

    public List<Venda> listarVendas() {
        return List.copyOf(vendas.values());
    }

    public Venda buscarVenda(String id) {
        Venda venda = vendas.get(id);
        if (venda == null) throw new IllegalArgumentException("Venda não encontrada: " + id);
        return venda;
    }

    public List<Venda> listarVendas(Evento evento) {
        return vendas.values().stream()
                .filter(venda -> venda.getEvento() == evento)
                .toList();
    }

    public List<Ingresso> listarIngressos(Evento evento) {
        return listarVendas(evento).stream()
                .flatMap(venda -> venda.getIngressos().stream())
                .toList();
    }

    public void registrarVenda(Venda venda) {
        validarERegistrar(venda, LocalDateTime.now());
    }

    // A carga histórica considera o instante original da venda, não a data da execução.
    private void validarERegistrar(Venda venda, LocalDateTime instante) {
        if (venda == null || vendas.containsKey(venda.getId())) {
            throw new IllegalArgumentException("Venda nula ou identificador já cadastrado.");
        }
        Evento evento = venda.getEvento();
        if (eventos.get(evento.getId()) != evento) {
            throw new IllegalArgumentException("Evento não cadastrado.");
        }
        if (evento.getData().atTime(evento.getHorarioInicio()).isBefore(instante)
                || evento.getData().atTime(evento.getHorarioInicio()).isBefore(venda.getDataHora())) {
            throw new IllegalArgumentException("Não é permitido vender para evento passado.");
        }
        if (venda.getIngressos().isEmpty()) {
            throw new IllegalArgumentException("A venda precisa ter ao menos um ingresso.");
        }
        if (venda.getIngressos().size() > disponibilidade(evento)) {
            throw new IllegalArgumentException("Capacidade do evento excedida.");
        }
        int promocionais = contarPromocionais(venda.getIngressos());
        if (promocionais > disponibilidadePromocional(evento)) {
            throw new IllegalArgumentException("Cota promocional excedida.");
        }
        Set<String> idsRegistrados = vendas.values().stream()
                .flatMap(vendaRegistrada -> vendaRegistrada.getIngressos().stream())
                .map(Ingresso::getId)
                .collect(Collectors.toSet());
        List<Ingresso> ingressos = venda.getIngressos();
        boolean ingressoInvalido = ingressos.stream()
                .anyMatch(ingresso -> ingresso.getEvento() != evento
                        || idsRegistrados.contains(ingresso.getId()));
        boolean idsRepetidos = ingressos.stream().map(Ingresso::getId).distinct().count() != ingressos.size();
        boolean cpfsRepetidos = ingressos.stream().map(Ingresso::getCpfParticipante).distinct().count() != ingressos.size();
        if (ingressoInvalido || idsRepetidos || cpfsRepetidos) {
            throw new IllegalArgumentException("Ingresso de outro evento, ID ou CPF repetido.");
        }
        
        venda.marcarRegistrada();
        vendas.put(venda.getId(), venda);
        evento.adicionarVendidos(ingressos.size());
    }

    public int quantidadeVendida(Evento evento) {
        return evento.getVendidos();
    }

    public int disponibilidade(Evento evento) {
        return evento.getCapacidadeMaxima() - quantidadeVendida(evento);
    }

    public int disponibilidadePromocional(Evento evento) {
        int vendidos = contarPromocionais(listarIngressos(evento));
        int cotaRestante = evento.getLimiteIngressosPromocionais() - vendidos;
        return Math.min(disponibilidade(evento), cotaRestante);
    }

    public BigDecimal arrecadacao(Evento evento) {
        return listarIngressos(evento).stream()
                .map(Ingresso::calcularPreco)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public double ocupacao(Evento evento) {
        return 100.0 * quantidadeVendida(evento) / evento.getCapacidadeMaxima();
    }

    public long participantesEntradaAntecipada(Evento evento) {
        return listarIngressos(evento).stream()
                .filter(Ingresso::permiteEntradaAntecipada)
                .count();
    }

    public List<Evento> eventosFuturos() {
        return eventos.values().stream()
                .filter(evento -> !evento.isPassado())
                .sorted(ordemPorDataEHorario())
                .toList();
    }

    public List<Evento> eventosPassados() {
        return eventos.values().stream()
                .filter(Evento::isPassado)
                .sorted(ordemPorDataEHorario())
                .toList();
    }

    public List<Evento> filtrarEventos(LocalDate inicio, LocalDate fim, String local) {
        if (inicio != null && fim != null && inicio.isAfter(fim)) {
            throw new IllegalArgumentException("Período inválido.");
        }
        return eventos.values().stream()
                .filter(evento -> inicio == null || !evento.getData().isBefore(inicio))
                .filter(evento -> fim == null || !evento.getData().isAfter(fim))
                .filter(evento -> local == null || local.isBlank() || evento.getLocal().equalsIgnoreCase(local))
                .sorted(ordemPorDataEHorario())
                .toList();
    }

    public List<Evento> rankingEventos() {
        return eventos.values().stream()
                .sorted(Comparator.comparingInt(this::quantidadeVendida).reversed())
                .toList();
    }

    public Map<String, BigDecimal> arrecadacaoPorModalidade(Evento evento) {
        return listarIngressos(evento).stream()
                .collect(Collectors.groupingBy(this::modalidade,
                        Collectors.reducing(BigDecimal.ZERO, Ingresso::calcularPreco, BigDecimal::add)));
    }

    public List<String> modalidadesMaisVendidas(Evento evento) {
        Map<String, Integer> contagens = listarIngressos(evento).stream()
                .collect(Collectors.groupingBy(this::modalidade, Collectors.summingInt(ingresso -> 1)));
        int maiorQuantidade = contagens.values().stream()
                .mapToInt(Integer::intValue)
                .max()
                .orElse(0);
        return contagens.entrySet().stream()
                .filter(entrada -> entrada.getValue() == maiorQuantidade)
                .map(Map.Entry::getKey)
                .sorted()
                .toList();
    }

    private int contarPromocionais(List<Ingresso> ingressos) {
        return (int) ingressos.stream()
                .filter(IngressoPromocional.class::isInstance)
                .count();
    }

    private Comparator<Evento> ordemPorDataEHorario() {
        return Comparator.comparing(Evento::getData).thenComparing(Evento::getHorarioInicio);
    }

    public String modalidade(Ingresso ingresso) {
        return ingresso.getClass().getSimpleName().replace("Ingresso", "");
    }

    public Ingresso criarIngresso(String id, String modalidade, String nome, String cpf,
                                  Evento evento, String justificativa) {
        return switch (modalidade) {
            case "INTEIRA" -> new IngressoInteiro(id, nome, cpf, evento);
            case "MEIA_ENTRADA" -> new IngressoMeia(id, nome, cpf, evento, justificativa);
            case "VIP" -> new IngressoVip(id, nome, cpf, evento);
            case "PROMOCIONAL" -> new IngressoPromocional(id, nome, cpf, evento);
            default -> throw new IllegalArgumentException("Modalidade desconhecida: " + modalidade);
        };
    }

    private void carregarDados() {
        try {
            Map<String, LeitorDadosCsv.ModalidadeEventoCsv> modalidades = new HashMap<>();
            LeitorDadosCsv.lerModalidades(Path.of("modalidades_evento.csv")).forEach(modalidade -> {
                if (modalidades.containsKey(modalidade.eventoId())) {
                    throw new IllegalStateException("Modalidade de evento repetida: " + modalidade.eventoId());
                }
                modalidades.put(modalidade.eventoId(), modalidade);
            });
            LeitorDadosCsv.lerEventos(Path.of("eventos.csv")).forEach(e -> {
                LeitorDadosCsv.ModalidadeEventoCsv m = modalidades.get(e.id());
                if (m == null) throw new IllegalArgumentException("Parâmetros promocionais ausentes: " + e.id());
                cadastrarEvento(new Evento(e.id(), e.titulo(), e.descricao(), e.data(), e.horarioInicio(),
                        e.local(), e.capacidade(), e.precoBase(),
                        BigDecimal.valueOf(m.descontoPromocionalPercentual()).movePointLeft(2), m.limitePromocional()));
            });
            Map<String, Venda> historico = new LinkedHashMap<>();
            LeitorDadosCsv.lerVendas(Path.of("vendas.csv")).forEach(v -> {
                Venda venda = new Venda(v.id(), v.comprador(), v.dataHora(), buscarEvento(v.eventoId()));
                if (historico.containsKey(v.id())) {
                    throw new IllegalArgumentException("ID de venda repetido: " + v.id());
                }
                historico.put(v.id(), venda);
            });
            LeitorDadosCsv.lerIngressos(Path.of("ingressos.csv")).forEach(i -> {
                Venda venda = historico.get(i.vendaId());
                if (venda == null) throw new IllegalArgumentException("Venda do ingresso não encontrada: " + i.id());
                venda.adicionarIngresso(criarIngresso(i.id(), i.modalidade(), i.participanteNome(),
                        i.participanteCpf(), venda.getEvento(), i.justificativa()));
            });
            historico.values().forEach(venda -> validarERegistrar(venda, venda.getDataHora()));
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível carregar os CSV iniciais.", e);
        }
    }
}
