package controlegastos.console;

import controlegastos.repositorio.GastoRepositorioMemoria;
import controlegastos.servico.GastoServico;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testa o menu como um usuário: digita linhas e confere o que apareceu na tela.
 */
class ConsoleAppTest {

    private static final Clock RELOGIO =
            Clock.fixed(Instant.parse("2026-12-14T15:00:00Z"), ZoneId.of("America/Sao_Paulo"));

    private GastoServico servico;

    @BeforeEach
    void criarServico() {
        servico = new GastoServico(new GastoRepositorioMemoria(), RELOGIO);
    }

    /** Roda o app com as linhas digitadas e devolve tudo o que foi impresso. */
    private String rodar(String... linhas) {
        String digitado = String.join("\n", linhas) + "\n";
        ByteArrayOutputStream tela = new ByteArrayOutputStream();
        PrintStream saida = new PrintStream(tela, true, StandardCharsets.UTF_8);

        new ConsoleApp(new Scanner(digitado), saida, servico).executar();

        return tela.toString(StandardCharsets.UTF_8);
    }

    @Test
    void registraGastoEMostraNoResumo() {
        String tela = rodar(
                "1", "Almoço", "45,90", "", "1",   // registrar com data de hoje
                "1", "Uber", "20", "ontem", "2",
                "4", "",                           // resumo do mês atual
                "0");

        assertTrue(tela.contains("Gasto #1 registrado."), tela);
        assertTrue(tela.contains("Gasto #2 registrado."), tela);
        assertTrue(tela.contains("Resumo de 12/2026:"), tela);
        assertTrue(tela.contains("Alimentação        R$ 45,90"), tela);
        assertTrue(tela.contains("TOTAL              R$ 65,90"), tela);
        assertTrue(tela.endsWith("Até logo!" + System.lineSeparator()), tela);
    }

    @Test
    void perguntaDeNovoQuandoADigitacaoEInvalida() {
        String tela = rodar(
                "1", "", "Café", "abc", "5,50", "31/02/2026", "15/12/2026", "13/12/2026", "9", "lazer",
                "0");

        assertTrue(tela.contains("Erro: A descrição é obrigatória."), tela);
        assertTrue(tela.contains("Erro: Valor inválido: \"abc\""), tela);
        assertTrue(tela.contains("Erro: Data inválida: \"31/02/2026\""), tela);
        assertTrue(tela.contains("Erro: A data não pode estar no futuro."), tela);
        assertTrue(tela.contains("Erro: Categoria inválida: \"9\""), tela);
        assertTrue(tela.contains("Gasto #1 registrado."), tela);

        var gasto = servico.listarTodos().getFirst();
        assertEquals("Café", gasto.descricao());
        assertEquals(new BigDecimal("5.50"), gasto.valor());
    }

    @Test
    void listaFiltraPorMesERemove() {
        String tela = rodar(
                "1", "Mercado", "1.234,56", "10/11/2026", "3",
                "3", "11/2026",
                "5", "1",
                "5", "1",
                "2",
                "0");

        assertTrue(tela.contains("#1    10/11/2026  Moradia         R$ 1.234,56  Mercado"), tela);
        assertTrue(tela.contains("Total de 11/2026: R$ 1.234,56"), tela);
        assertTrue(tela.contains("Gasto #1 removido."), tela);
        assertTrue(tela.contains("Gasto #1 não encontrado."), tela);
        assertTrue(tela.contains("Nenhum gasto encontrado."), tela);
    }

    @Test
    void resumoSemGastosEOpcaoInvalida() {
        String tela = rodar("4", "01/2026", "x", "0");

        assertTrue(tela.contains("Nenhum gasto em 01/2026."), tela);
        assertTrue(tela.contains("Opção inválida."), tela);
    }

    @Test
    void ignoraBomInvisivelNoInicioDaEntrada() {
        String tela = rodar("﻿2", "0");

        assertTrue(tela.contains("Nenhum gasto encontrado."), tela);
        assertTrue(!tela.contains("Opção inválida."), tela);
    }

    @Test
    void saiSemErroQuandoAEntradaAcabaNoMeioDoCadastro() {
        String tela = rodar("1", "Café"); // sem "0": a entrada termina antes

        assertTrue(tela.endsWith("Até logo!" + System.lineSeparator()), tela);
        assertTrue(servico.listarTodos().isEmpty());
    }
}
