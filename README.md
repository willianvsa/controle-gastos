# Controle de Gastos 💰

<!-- Depois de subir no GitHub, troque SEU-USUARIO pelo seu usuário para o selo funcionar -->
![Testes](https://github.com/SEU-USUARIO/controle-gastos/actions/workflows/testes.yml/badge.svg)

Aplicação de console em **Java 21** para registrar e acompanhar gastos pessoais, com foco em código limpo e **testes automatizados** (JUnit 5).

## Funcionalidades

- Registrar gastos com descrição, valor, data e categoria
- Listar todos os gastos ou só os de um mês
- Resumo mensal: total por categoria e total geral
- Remover gastos
- Entrada no formato brasileiro: `1.234,56`, `R$ 45,90`, `dd/mm/aaaa`, `hoje`, `ontem`
- Validação com mensagens claras (valor negativo, data inexistente como 31/02, data no futuro...)

## Exemplo

```
Opção: 2
#2    13/12/2026  Transporte      R$ 1.500,00  Uber
#1    14/12/2026  Alimentação        R$ 12,34  Almoço

Opção: 4
Mês (mm/aaaa, Enter = 12/2026):
Resumo de 12/2026:
  Alimentação        R$ 12,34
  Transporte      R$ 1.500,00
  TOTAL           R$ 1.512,34
```

## Como rodar

Pré-requisitos: JDK 21 e Maven 3.9+.

```bash
mvn package                               # compila e roda os testes
java -jar target/controle-gastos-1.0.0.jar
```

Só os testes: `mvn test`

## Estrutura

```
src/main/java/controlegastos
├── modelo/        Gasto (record com validação) e Categoria (enum)
├── repositorio/   GastoRepositorio (interface) + implementação em memória
├── servico/       Regras de negócio: filtros, totais, data no futuro
├── console/       Menu (ConsoleApp) e conversão de texto pt-BR (Conversor)
└── Main.java
```

## Decisões técnicas

- **`BigDecimal` para dinheiro**: `double` erra contas simples (`0.1 + 0.2 = 0.30000000000000004`). Há um teste que prova isso.
- **`Clock` injetado**: a data de "hoje" vem de um relógio que os testes fixam, então os testes dão o mesmo resultado em qualquer dia.
- **Repositório como interface**: trocar memória por arquivo ou banco não mexe no resto do código.
- **Console testável**: o menu recebe `Scanner` e `PrintStream`, então os testes simulam um usuário digitando.

## Testes

86 testes JUnit 5 (unitários e parametrizados), cobrindo:

- validações do modelo (valores zero/negativos, mais de 2 casas, campos vazios)
- conversão de valores e datas no formato brasileiro, incluindo casos inválidos e ano bissexto
- filtros e totais por mês e categoria, incluindo bordas (primeiro e último dia do mês)
- sessões completas do menu, com entradas inválidas e fim inesperado da entrada

## Próximos passos

- [x] Etapa 1: console com dados em memória
- [ ] Etapa 2: salvar em arquivo CSV e depois em banco (H2/PostgreSQL)
- [ ] Etapa 3: API REST com Spring Boot
- [ ] Etapa 4: registrar gastos em linguagem natural com IA ("gastei 45 no almoço ontem")
