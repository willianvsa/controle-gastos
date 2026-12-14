package controlegastos;

import controlegastos.console.ConsoleApp;
import controlegastos.repositorio.GastoRepositorioMemoria;
import controlegastos.servico.GastoServico;

import java.nio.charset.Charset;
import java.time.Clock;
import java.util.Scanner;

/** Ponto de partida: monta as peças e abre o menu. */
public class Main {

    public static void main(String[] args) {
        GastoServico servico = new GastoServico(new GastoRepositorioMemoria(), Clock.systemDefaultZone());
        // No Windows o terminal pode não usar UTF-8; ler na codificação dele evita acentos trocados.
        Charset codificacao = System.console() != null ? System.console().charset() : Charset.defaultCharset();
        new ConsoleApp(new Scanner(System.in, codificacao), System.out, servico).executar();
    }
}
