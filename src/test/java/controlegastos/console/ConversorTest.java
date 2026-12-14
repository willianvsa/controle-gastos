package controlegastos.console;

import controlegastos.modelo.Categoria;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConversorTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 14);

    // ---------- valor ----------

    @ParameterizedTest(name = "\"{0}\" vira {1}")
    @CsvSource(delimiter = '|', value = {
            "45,90        | 45.90",
            "45,9         | 45.9",
            "30           | 30",
            "45.90        | 45.90",
            "1.500        | 1500",
            "1.234,56     | 1234.56",
            "1234,56      | 1234.56",
            "R$ 12,00     | 12.00",
            "R$12         | 12",
            "'  7,5  '    | 7.5",
            "1.000.000,00 | 1000000.00",
    })
    void leValoresNoFormatoBrasileiro(String texto, String esperado) {
        assertEquals(new BigDecimal(esperado), Conversor.lerValor(texto));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"abc", "-10", "10,555", "1,2,3", "1.50.0", "12.3456", ",50", "10,", "1 000", "R$"})
    void recusaValoresInvalidos(String texto) {
        assertThrows(IllegalArgumentException.class, () -> Conversor.lerValor(texto));
    }

    // ---------- data ----------

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "hoje", "HOJE"})
    void dataVaziaOuHojeEHoje(String texto) {
        assertEquals(HOJE, Conversor.lerData(texto, HOJE));
    }

    @Test
    void ontemEUmDiaAntes() {
        assertEquals(LocalDate.of(2026, 12, 13), Conversor.lerData("ontem", HOJE));
        assertEquals(LocalDate.of(2026, 12, 31), Conversor.lerData("ontem", LocalDate.of(2027, 1, 1)));
    }

    @Test
    void leDataDiaMesAno() {
        assertEquals(LocalDate.of(2026, 3, 5), Conversor.lerData("05/03/2026", HOJE));
        assertEquals(LocalDate.of(2024, 2, 29), Conversor.lerData("29/02/2024", HOJE)); // ano bissexto
    }

    @ParameterizedTest
    @ValueSource(strings = {"31/02/2026", "29/02/2026", "2026-12-01", "1/3/2026", "32/01/2026", "amanhã"})
    void recusaDatasInvalidas(String texto) {
        assertThrows(IllegalArgumentException.class, () -> Conversor.lerData(texto, HOJE));
    }

    // ---------- mês ----------

    @Test
    void leMes() {
        YearMonth atual = YearMonth.of(2026, 12);
        assertEquals(atual, Conversor.lerMes("", atual));
        assertEquals(atual, Conversor.lerMes(null, atual));
        assertEquals(YearMonth.of(2026, 1), Conversor.lerMes("01/2026", atual));
        assertThrows(IllegalArgumentException.class, () -> Conversor.lerMes("13/2026", atual));
        assertThrows(IllegalArgumentException.class, () -> Conversor.lerMes("dezembro", atual));
    }

    // ---------- categoria ----------

    @ParameterizedTest
    @CsvSource({
            "1,           ALIMENTACAO",
            "7,           OUTROS",
            "alimentacao, ALIMENTACAO",
            "Saúde,       SAUDE",
            "LAZER,       LAZER",
    })
    void leCategoriaPorNumeroOuNome(String texto, Categoria esperada) {
        assertEquals(esperada, Conversor.lerCategoria(texto));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"0", "8", "-1", "99999999999999", "comida"})
    void recusaCategoriaInvalida(String texto) {
        assertThrows(IllegalArgumentException.class, () -> Conversor.lerCategoria(texto));
    }

    // ---------- id ----------

    @Test
    void leId() {
        assertEquals(3, Conversor.lerId(" 3 "));
        for (String invalido : new String[]{null, "", "0", "-2", "abc", "1.5"}) {
            assertThrows(IllegalArgumentException.class, () -> Conversor.lerId(invalido), "entrada: " + invalido);
        }
    }

    // ---------- formatação ----------

    @Test
    void formataMoedaDataEMes() {
        assertEquals("R$ 1.234,50", Conversor.moeda(new BigDecimal("1234.5")));
        assertEquals("R$ 0,00", Conversor.moeda(new BigDecimal("0.00")));
        assertEquals("05/03/2026", Conversor.data(LocalDate.of(2026, 3, 5)));
        assertEquals("03/2026", Conversor.mes(YearMonth.of(2026, 3)));
    }
}
