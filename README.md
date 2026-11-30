# Sistema de Gestão de Eventos e Ingressos — tfPOO

Trabalho de Programação Orientada a Objetos para gerenciar eventos e vendas de
ingressos. A aplicação utiliza Java 25, Spring Boot 4.1.0, Vaadin 25.2.1 e Maven.
Os dados são mantidos em memória e carregados inicialmente de arquivos CSV.

## Instruções de execução

### Executar em desenvolvimento

Abra o terminal na pasta `tfPOO`, onde está o `pom.xml`, e execute:

```bash
mvn spring-boot:run
```

Após a inicialização, acesse [http://localhost:8080](http://localhost:8080).
Para encerrar a aplicação, pressione `Ctrl+C` no terminal.

Pelo IntelliJ IDEA, também é possível executar o método `main` de
`src/main/java/projeto/App.java`. Nesse caso, configure o diretório de execução
como a pasta `tfPOO`.

### Arquivos de dados iniciais

Os quatro arquivos abaixo devem permanecer na pasta `tfPOO`, que deve ser o
diretório de execução tanto pelo Maven quanto pelo IntelliJ ou pelo JAR:

| Arquivo | Conteúdo |
| --- | --- |
| `eventos.csv` | Dados dos eventos, incluindo data, horário, capacidade e preço-base |
| `modalidades_evento.csv` | Percentual de desconto e cota promocional de cada evento |
| `vendas.csv` | Identificador, evento, comprador e data/hora das vendas iniciais |
| `ingressos.csv` | Ingressos individuais, participantes, modalidades e justificativas |

Os arquivos usam UTF-8, separador `;`, cabeçalho na primeira linha e datas em
formato ISO. O carregamento acontece na criação do serviço `SistemaEventos`.
Os CSV são lidos, mas não recebem as alterações feitas pela interface.
Ao reiniciar a aplicação, os dados voltam ao estado dos arquivos iniciais.

## Funcionalidades pela interface

O menu permite listar eventos, consultar detalhes e disponibilidade, filtrar por
período ou local, cadastrar eventos, registrar vendas, consultar os ingressos de
cada venda e acessar relatórios. A tela de nova venda permite reunir diferentes
modalidades antes de finalizar a operação.

Os relatórios apresentam quantidade vendida, arrecadação, ocupação, ranking de
eventos, modalidades mais vendidas e quantidade de participantes com direito à
entrada antecipada. Também é possível consultar a arrecadação por modalidade de
um evento. A listagem de eventos oferece consultas de futuros e já realizados.

## Decisões de modelagem

- **Evento:** reúne os dados do evento e sua configuração promocional. Não há
  operações públicas de edição ou exclusão após o cadastro. As quatro modalidades
  estão disponíveis para todos os eventos, respeitando capacidade e cota.
- **Ingresso:** classe abstrata com identificador, nome e CPF do participante e
  referência ao evento. As subclasses `IngressoInteiro`, `IngressoMeia`,
  `IngressoVip` e `IngressoPromocional` implementam `calcularPreco()` e
  `permiteEntradaAntecipada()`. A meia exige justificativa e somente o VIP oferece
  o benefício de entrada antecipada previsto no enunciado.
- **Venda:** reúne comprador, data/hora, evento e uma coleção de ingressos
  individuais, que podem ter modalidades diferentes. Todos pertencem ao mesmo
  evento. O total é calculado pela soma dos preços dos ingressos. Após o registro,
  novos ingressos não podem ser adicionados à venda.
- **SistemaEventos:** serviço compartilhado entre as telas por injeção de
  dependência do Spring. Centraliza cadastros, validação e registro de vendas,
  disponibilidade e consultas gerenciais. Eventos e vendas são armazenados em
  mapas indexados por identificadores únicos.
- **LeitorDadosCsv e interface:** o leitor converte as linhas em registros de
  dados; o serviço incorpora esses registros ao modelo e aplica as validações.
  As telas Vaadin ficam em `projeto.classesFront` e utilizam o serviço para
  executar as regras de negócio.

IDs e CPFs são representados por `String`, preservando zeros à esquerda. O CPF
aceita exatamente 11 dígitos, sem validar dígitos verificadores. Ele pode aparecer
em vendas diferentes, mas não se repetir dentro da mesma venda. Valores monetários
e descontos são representados por `BigDecimal`; o desconto percentual do CSV,
como `20`, é convertido para a fração `0.20` utilizada no cálculo.

Antes do registro, a venda é validada quanto a evento cadastrado, data, capacidade,
cota promocional e unicidade dos identificadores e CPFs. Se alguma validação
falhar, a venda não é registrada e a disponibilidade não é consumida. As listas
retornadas pelas consultas não permitem alteração direta.

### Exemplos de polimorfismo e Streams

`Venda.calcularValorTotal()` percorre uma coleção de `Ingresso` e chama
`calcularPreco()` em cada objeto. A implementação executada depende da subclasse:
inteira custa 100% do preço-base, meia 50%, VIP 150% e promocional aplica o desconto
do evento. O cálculo do total não precisa testar o tipo de cada ingresso.

`SistemaEventos.participantesEntradaAntecipada()` utiliza
`filter(Ingresso::permiteEntradaAntecipada)` para contar os ingressos que oferecem
o benefício. Esse é o segundo comportamento polimórfico exigido.

As consultas também utilizam `filter` para selecionar eventos por período ou
local, `sorted` para ordenar eventos futuros e rankings, `flatMap` para reunir
ingressos das vendas e `groupingBy` com `reducing` ou `summingInt` para calcular
arrecadação e contagens por modalidade.

## Registro de esclarecimentos de requisitos

| Tema | Comportamento atual |
| --- | --- |
| Vendas históricas dos CSV | São validadas considerando a data/hora original da venda, permitindo carregar vendas de eventos já realizados. Novas vendas também são verificadas contra o instante atual. |
| Definição de evento passado | O evento é considerado passado quando sua data e horário de início são anteriores ao instante da consulta ou validação. |
| Empate na modalidade mais vendida | A consulta retorna todas as modalidades empatadas na maior quantidade, em ordem alfabética. Sem vendas, retorna uma lista vazia. |
| Arredondamento monetário | Os cálculos preservam a precisão de `BigDecimal`; a interface apresenta duas casas decimais com `HALF_UP`. Frações de centavo podem causar diferença entre a soma dos preços exibidos e o total exibido. |
