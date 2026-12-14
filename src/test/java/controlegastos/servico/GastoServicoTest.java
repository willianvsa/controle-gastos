package controlegastos.servico;

import controlegastos.modelo.Categoria;
import controlegastos.modelo.Gasto;
import controlegastos.repositorio.GastoRepositorioMemoria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import static controlegastos.modelo.Categoria.ALIMENTACAO;
import static controlegastos.modelo.Categoria.LAZER;
import static controlegastos.modelo.Categoria.TRANSPORTE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GastoServicoTest {

    // Relógio parado em 14/12/2026 ao meio-dia, horário de Brasília.
    private static final ZoneId SP = ZoneId.of("America/Sao_Paulo");
    private static final Clock RELOGIO = Clock.fixed(Instant.parse("2026-12-14T15:00:00Z"), SP);
    private static final YearMonth DEZEMBRO = YearMonth.of(2026, 12);

    private GastoServico servico;

    @BeforeEach
    void criarServico() {
        servico = new GastoServico(new GastoRepositorioMemoria(), RELOGIO);
    }

    private Gasto registrar(String descricao, String valor, LocalDate data, Categoria categoria) {
        return servico.registrar(descricao, new BigDecimal(valor), data, categoria);
    }

    @Test
    void hojeVemDoRelogio() {
        assertEquals(LocalDate.of(2026, 12, 14), servico.hoje());
    }

    @Test
    void registraComIdGerado() {
        Gasto g = registrar("Almoço", "45.90", LocalDate.of(2026, 12, 14), ALIMENTACAO);

        assertEquals(1, g.id());
        assertEquals(List.of(g), servico.listarTodos());
    }

    @Test
    void recusaDataNoFuturoMasAceitaHoje() {
        var erro = assertThrows(IllegalArgumentException.class,
                () -> registrar("Cinema", "30", LocalDate.of(2026, 12, 15), LAZER));
        assertEquals("A data não pode estar no futuro.", erro.getMessage());
        assertTrue(servico.listarTodos().isEmpty());

        registrar("Cinema", "30", LocalDate.of(2026, 12, 14), LAZER);
        assertEquals(1, servico.listarTodos().size());
    }

    @Test
    void recusaDadosInvalidosSemSalvarNada() {
        assertThrows(IllegalArgumentException.class, () -> servico.registrar("Café", null, servico.hoje(), LAZER));
        assertThrows(IllegalArgumentException.class, () -> servico.registrar("Café", BigDecimal.ONE, null, LAZER));
        assertTrue(servico.listarTodos().isEmpty());
    }

    @Test
    void listaOrdenadoPorDataEDepoisPorCadastro() {
        Gasto dia10 = registrar("B", "1", LocalDate.of(2026, 12, 10), LAZER);
        Gasto dia05 = registrar("A", "1", LocalDate.of(2026, 12, 5), LAZER);
        Gasto dia10Depois = registrar("C", "1", LocalDate.of(2026, 12, 10), LAZER);

        assertEquals(List.of(dia05, dia10, dia10Depois), servico.listarTodos());
    }

    @Test
    void filtraPorMesIncluindoPrimeiroEUltimoDia() {
        Gasto primeiro = registrar("A", "10", LocalDate.of(2026, 12, 1), LAZER);
        Gasto ultimoDeNovembro = registrar("B", "20", LocalDate.of(2026, 11, 30), LAZER);
        Gasto dezembroDoAnoPassado = registrar("C", "30", LocalDate.of(2025, 12, 31), LAZER);

        assertEquals(List.of(primeiro), servico.listarDoMes(DEZEMBRO));
        assertEquals(List.of(ultimoDeNovembro), servico.listarDoMes(YearMonth.of(2026, 11)));
        assertEquals(List.of(dezembroDoAnoPassado), servico.listarDoMes(YearMonth.of(2025, 12)));
    }

    @Test
    void filtraPorCategoria() {
        Gasto uber = registrar("Uber", "20", LocalDate.of(2026, 12, 2), TRANSPORTE);
        registrar("Pizza", "60", LocalDate.of(2026, 12, 3), ALIMENTACAO);

        assertEquals(List.of(uber), servico.listarPorCategoria(TRANSPORTE));
        assertTrue(servico.listarPorCategoria(LAZER).isEmpty());
    }

    @Test
    void totalDoMesSomaSemErroDeArredondamento() {
        // Com double, 0.1 + 0.2 daria 0.30000000000000004. Com BigDecimal, não.
        registrar("A", "0.10", LocalDate.of(2026, 12, 1), LAZER);
        registrar("B", "0.20", LocalDate.of(2026, 12, 2), LAZER);
        registrar("Fora do mês", "100", LocalDate.of(2026, 11, 2), LAZER);

        assertEquals(new BigDecimal("0.30"), servico.totalDoMes(DEZEMBRO));
    }

    @Test
    void totalDeMesSemGastosEZeroComDuasCasas() {
        assertEquals(new BigDecimal("0.00"), servico.totalDoMes(DEZEMBRO));
        assertTrue(servico.totalPorCategoria(DEZEMBRO).isEmpty());
    }

    @Test
    void totalPorCategoriaAgrupaENaOrdemDoEnum() {
        registrar("Uber", "20.00", LocalDate.of(2026, 12, 2), TRANSPORTE);
        registrar("Almoço", "45.90", LocalDate.of(2026, 12, 3), ALIMENTACAO);
        registrar("Jantar", "54.10", LocalDate.of(2026, 12, 4), ALIMENTACAO);

        Map<Categoria, BigDecimal> totais = servico.totalPorCategoria(DEZEMBRO);

        assertEquals(List.of(ALIMENTACAO, TRANSPORTE), List.copyOf(totais.keySet()));
        assertEquals(new BigDecimal("100.00"), totais.get(ALIMENTACAO));
        assertEquals(new BigDecimal("20.00"), totais.get(TRANSPORTE));
    }

    @Test
    void removeExistenteEInformaQuandoNaoExiste() {
        Gasto g = registrar("Café", "5", LocalDate.of(2026, 12, 1), LAZER);

        assertTrue(servico.remover(g.id()));
        assertFalse(servico.remover(g.id()));
        assertFalse(servico.remover(999));
        assertTrue(servico.listarTodos().isEmpty());
    }

    @Test
    void parametrosNulosSaoRecusados() {
        assertThrows(NullPointerException.class, () -> new GastoServico(null, RELOGIO));
        assertThrows(NullPointerException.class, () -> new GastoServico(new GastoRepositorioMemoria(), null));
        assertThrows(NullPointerException.class, () -> servico.listarDoMes(null));
        assertThrows(NullPointerException.class, () -> servico.listarPorCategoria(null));
    }
}
