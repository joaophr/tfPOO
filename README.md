# tfPOO

Projeto criado automaticamente com:

- Java 25
- Spring Boot 4.1.0
- Vaadin 25.2.1
- Maven

## Executar em modo de desenvolvimento

```bash
mvn spring-boot:run
```

Depois acesse:

```text
http://localhost:8080
```

## Executar os testes

```bash
mvn test
```

## Gerar pacote de desenvolvimento

```bash
mvn clean package
```

## Gerar pacote de produção

```bash
mvn clean package -Pproduction
```

O arquivo gerado estará em:

```text
target/tfPOO-1.0-SNAPSHOT.jar
```

## Executar o JAR

```bash
java -jar target/tfPOO-1.0-SNAPSHOT.jar
```

## Backend e modelagem

`SistemaEventos` é um serviço Spring compartilhado, com cadastro de eventos, registro
atômico de vendas e consultas em memória. Pode ser recebido no construtor das telas
Vaadin por injeção de dependência. As telas existentes foram preservadas: o menu
atualmente aponta todos os itens para `MainView`, que só mostra o título; ainda
faltam os formulários e a apresentação das consultas para concluir a demonstração
pela interface exigida no enunciado.

Os quatro CSV fornecidos estão na raiz de `tfPOO` e são carregados ao instanciar
`SistemaEventos`. `LeitorDadosCsv` lê os arquivos do sistema de arquivos, relativos
ao diretório de execução. Execute os comandos Maven e o JAR a partir da pasta
`tfPOO`, mantendo os quatro CSV nessa pasta. IDs e CPFs são strings para preservar os valores originais.
O desconto do CSV (20) é convertido para a fração usada pelo modelo (0.20).
Vendas históricas são validadas na data original; novas vendas consideram também
a data/hora atual. Depois do registro, a coleção da venda não pode ser modificada.

`Ingresso` e suas quatro subclasses calculam preços e o benefício VIP de forma
polimórfica. As consultas usam `filter`, `map`, `sorted`, `groupingBy`, `reducing`
e `summingInt`. `modalidadesMaisVendidas` retorna todas as líderes se houver empate.
Para consultar justificativas de meia-entrada, use `IngressoMeia.getJustificativa()`.
O benefício VIP é a entrada 60 minutos antes do horário do evento.
