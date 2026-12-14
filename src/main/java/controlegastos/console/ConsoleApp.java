package controlegastos.console;

import controlegastos.modelo.Categoria;
import controlegastos.modelo.Gasto;
import controlegastos.servico.GastoServico;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;
import java.util.function.Function;

/**
 * O menu do console. Recebe a entrada (Scanner) e a saída (PrintStream) de fora:
 * no programa de verdade são o teclado e a tela; nos testes, um texto pronto
 * e um buffer em memória. Isso se chama injeção de dependência.
 */
public class ConsoleApp {

    private final Scanner entrada;
    private final PrintStream saida;
    private final GastoServico servico;

    public ConsoleApp(Scanner entrada, PrintStream saida, GastoServico servico) {
        this.entrada = Objects.requireNonNull(entrada, "entrada");
        this.saida = Objects.requireNonNull(saida, "saida");
        this.servico = Objects.requireNonNull(servico, "servico");
    }

    public void executar() {
        saida.println("=== Controle de Gastos ===");
        try {
            boolean continuar = true;
            while (continuar) {
                mostrarMenu();
                String opcao = lerLinha("Opção: ");
                continuar = switch (opcao) {
                    case "1" -> { registrar(); yield true; }
                    case "2" -> { listarTodos(); yield true; }
                    case "3" -> { listarDoMes(); yield true; }
                    case "4" -> { resumoDoMes(); yield true; }
                    case "5" -> { remover(); yield true; }
                    case "0" -> false;
                    default -> { saida.println("Opção inválida."); yield true; }
                };
            }
        } catch (FimDaEntrada e) {
            // Usuário fechou a entrada (Ctrl+Z / Ctrl+D) ou o teste acabou: sai sem erro.
        }
        saida.println("Até logo!");
    }

    private void mostrarMenu() {
        saida.println();
        saida.println("1 - Registrar gasto");
        saida.println("2 - Listar todos");
        saida.println("3 - Listar gastos do mês");
        saida.println("4 - Resumo do mês");
        saida.println("5 - Remover gasto");
        saida.println("0 - Sair");
    }

    private void registrar() {
        LocalDate hoje = servico.hoje();
        String descricao = perguntar("Descrição: ", texto -> {
            if (texto.isBlank()) {
                throw new IllegalArgumentException("A descrição é obrigatória.");
            }
            return texto;
        });
        BigDecimal valor = perguntar("Valor (ex.: 45,90): ", Conversor::lerValor);
        LocalDate data = perguntar("Data (dd/mm/aaaa, Enter = hoje, \"ontem\"): ", t -> {
            LocalDate lida = Conversor.lerData(t, hoje);
            if (lida.isAfter(hoje)) {
                throw new IllegalArgumentException("A data não pode estar no futuro.");
            }
            return lida;
        });
        saida.println(listaDeCategorias());
        Categoria categoria = perguntar("Categoria: ", Conversor::lerCategoria);
        try {
            Gasto gasto = servico.registrar(descricao, valor, data, categoria);
            saida.println("Gasto #" + gasto.id() + " registrado.");
        } catch (IllegalArgumentException e) {
            // Ex.: data no futuro, que só o serviço sabe validar.
            saida.println("Erro: " + e.getMessage());
        }
    }

    private void listarTodos() {
        imprimir(servico.listarTodos());
    }

    private void listarDoMes() {
        YearMonth mes = perguntarMes();
        imprimir(servico.listarDoMes(mes));
        saida.println("Total de " + Conversor.mes(mes) + ": " + Conversor.moeda(servico.totalDoMes(mes)));
    }

    private void resumoDoMes() {
        YearMonth mes = perguntarMes();
        Map<Categoria, BigDecimal> porCategoria = servico.totalPorCategoria(mes);
        if (porCategoria.isEmpty()) {
            saida.println("Nenhum gasto em " + Conversor.mes(mes) + ".");
            return;
        }
        saida.println("Resumo de " + Conversor.mes(mes) + ":");
        porCategoria.forEach((categoria, total) ->
                saida.printf("  %-12s %14s%n", categoria.nome(), Conversor.moeda(total)));
        saida.printf("  %-12s %14s%n", "TOTAL", Conversor.moeda(servico.totalDoMes(mes)));
    }

    private void remover() {
        long id = perguntar("Id do gasto: ", Conversor::lerId);
        saida.println(servico.remover(id) ? "Gasto #" + id + " removido." : "Gasto #" + id + " não encontrado.");
    }

    private YearMonth perguntarMes() {
        YearMonth atual = YearMonth.from(servico.hoje());
        return perguntar("Mês (mm/aaaa, Enter = " + Conversor.mes(atual) + "): ", t -> Conversor.lerMes(t, atual));
    }

    private void imprimir(List<Gasto> gastos) {
        if (gastos.isEmpty()) {
            saida.println("Nenhum gasto encontrado.");
            return;
        }
        for (Gasto g : gastos) {
            saida.printf("#%-4d %s  %-12s %14s  %s%n",
                    g.id(), Conversor.data(g.data()), g.categoria().nome(), Conversor.moeda(g.valor()), g.descricao());
        }
    }

    private static String listaDeCategorias() {
        StringBuilder sb = new StringBuilder("Categorias:");
        Categoria[] todas = Categoria.values();
        for (int i = 0; i < todas.length; i++) {
            sb.append(' ').append(i + 1).append('-').append(todas[i].nome());
        }
        return sb.toString();
    }

    /**
     * Pergunta até a resposta ser válida. O "conversor" é uma função
     * (texto -> valor) que lança IllegalArgumentException se o texto não servir.
     */
    private <T> T perguntar(String rotulo, Function<String, T> conversor) {
        while (true) {
            String texto = lerLinha(rotulo);
            try {
                return conversor.apply(texto);
            } catch (IllegalArgumentException e) {
                saida.println("Erro: " + e.getMessage());
            }
        }
    }

    private String lerLinha(String rotulo) {
        saida.print(rotulo);
        if (!entrada.hasNextLine()) {
            saida.println();
            throw new FimDaEntrada();
        }
        // ﻿ (BOM) é um caractere invisível que o Windows às vezes põe no início do texto.
        return entrada.nextLine().replace("﻿", "").strip();
    }

    /** Sinaliza que não há mais nada para ler. */
    private static final class FimDaEntrada extends RuntimeException {
        FimDaEntrada() {
            super(null, null, false, false); // sem stack trace: não é um erro de verdade
        }
    }
}
