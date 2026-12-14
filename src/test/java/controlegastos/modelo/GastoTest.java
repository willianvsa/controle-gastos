package controlegastos.modelo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GastoTest {

    private static final LocalDate DIA = LocalDate.of(2026, 12, 10);

    private static Gasto gasto(String descricao, String valor) {
        return new Gasto(0, descricao, valor == null ? null : new BigDecimal(valor), DIA, Categoria.ALIMENTACAO);
    }

    @Test
    void normalizaValorParaDuasCasasETiraEspacosDaDescricao() {
        Gasto g = gasto("  Almoço  ", "45");

        assertEquals("Almoço", g.descricao());
        assertEquals(new BigDecimal("45.00"), g.valor()); // equals do BigDecimal compara a escala também
    }

    @Test
    void aceitaZerosExtrasNasCasasDecimais() {
        assertEquals(new BigDecimal("10.50"), gasto("Café", "10.500").valor());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rejeitaDescricaoVazia(String descricao) {
        var erro = assertThrows(IllegalArgumentException.class, () -> gasto(descricao, "10"));
        assertEquals("A descrição é obrigatória.", erro.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.00", "-1"})
    void rejeitaValorZeroOuNegativo(String valor) {
        assertThrows(IllegalArgumentException.class, () -> gasto("Café", valor));
    }

    @Test
    void rejeitaValorNulo() {
        assertThrows(IllegalArgumentException.class, () -> gasto("Café", null));
    }

    @Test
    void rejeitaMaisDeDuasCasasDecimais() {
        var erro = assertThrows(IllegalArgumentException.class, () -> gasto("Café", "10.555"));
        assertEquals("O valor pode ter no máximo 2 casas decimais.", erro.getMessage());
    }

    @Test
    void rejeitaDataECategoriaNulas() {
        assertThrows(IllegalArgumentException.class,
                () -> new Gasto(0, "Café", BigDecimal.TEN, null, Categoria.LAZER));
        assertThrows(IllegalArgumentException.class,
                () -> new Gasto(0, "Café", BigDecimal.TEN, DIA, null));
    }

    @Test
    void rejeitaIdNegativo() {
        assertThrows(IllegalArgumentException.class,
                () -> new Gasto(-1, "Café", BigDecimal.TEN, DIA, Categoria.LAZER));
    }

    @Test
    void comIdCriaCopiaSemAlterarOriginal() {
        Gasto original = gasto("Café", "5");
        Gasto copia = original.comId(7);

        assertEquals(0, original.id());
        assertEquals(7, copia.id());
        assertEquals(original.valor(), copia.valor());
    }
}
