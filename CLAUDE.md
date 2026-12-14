# Controle de Gastos

Projeto de estudo (Java 21 + Maven + JUnit 5) que vai para o GitHub como portfólio.

## Etapas
1. Console em Java puro, dados em memória (atual).
2. Persistência: arquivo CSV, depois banco (H2/PostgreSQL) — basta criar outra implementação de `GastoRepositorio`.
3. API Spring Boot: POST /gastos, GET /gastos?mes=.
4. IA com Claude: "gastei 45 no almoço ontem" vira gasto; análise do mês.

## Regras do projeto
- Dinheiro sempre em `BigDecimal` com 2 casas; nunca `double`.
- Data de "hoje" vem de um `Clock` injetado (os testes usam relógio fixo).
- Entrada no formato brasileiro: valor `1.234,56`, data `dd/MM/aaaa`, mês `MM/aaaa`.
- Rodar `mvn test` antes de cada commit.
