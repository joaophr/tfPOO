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

`SistemaEventos` é uma classe Java com cadastro de eventos, registro atômico de
vendas e consultas em memória. Crie uma instância com `new SistemaEventos()` e
compartilhe essa mesma instância entre as telas para manter os dados consistentes. O menu já aponta para as respectivas telas, que atualmente exibem apenas títulos.
Ainda faltam os formulários e a apresentação das consultas para concluir a
demonstração pela interface exigida no enunciado.
Use `listarVendas()` para consultar todas as vendas, `listarVendas(evento)` para
filtrar por evento e `buscarVenda(id)` para acessar uma venda e seus ingressos.
As listas retornadas não permitem alteração.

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
