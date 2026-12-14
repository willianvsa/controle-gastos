package controlegastos.console;

import controlegastos.modelo.Categoria;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Converte o texto digitado (formato brasileiro) em objetos Java, e vice-versa.
 * Fica separado do menu para dar para testar cada regra sozinha.
 * Todos os métodos lançam IllegalArgumentException com mensagem amigável.
 */
public final class Conversor {

    private static final Locale BRASIL = Locale.of("pt", "BR");

    // "uuuu" + STRICT: rejeita datas que não existem, como 31/02/2026.
    private static final DateTimeFormatter DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter MES =
            DateTimeFormatter.ofPattern("MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    // Formatos de valor aceitos:
    private static final Pattern VIRGULA_DECIMAL = Pattern.compile("\\d{1,3}(\\.\\d{3})*,\\d{1,2}|\\d+,\\d{1,2}"); // 1.234,56 ou 1234,5
    private static final Pattern PONTO_DECIMAL = Pattern.compile("\\d+(\\.\\d{1,2})?");                      // 45 ou 45.90
    private static final Pattern SO_MILHAR = Pattern.compile("\\d{1,3}(\\.\\d{3})+");                         // 1.500

    private Conversor() {
        // classe utilitária: só métodos estáticos, ninguém cria objeto dela
    }

    /** "45,90", "R$ 1.234,56", "45.9", "1.500" (mil e quinhentos), "30". */
    public static BigDecimal lerValor(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Informe o valor.");
        }
        String limpo = texto.strip().replace("R$", "").strip();

        String normalizado;
        if (VIRGULA_DECIMAL.matcher(limpo).matches()) {
            normalizado = limpo.replace(".", "").replace(',', '.');
        } else if (SO_MILHAR.matcher(limpo).matches()) {
            normalizado = limpo.replace(".", "");
        } else if (PONTO_DECIMAL.matcher(limpo).matches()) {
            normalizado = limpo;
        } else {
            throw new IllegalArgumentException("Valor inválido: \"" + texto.strip() + "\". Use, por exemplo, 45,90.");
        }
        return new BigDecimal(normalizado);
    }

    /** Vazio ou "hoje" = hoje; "ontem" = ontem; ou uma data dd/MM/aaaa. */
    public static LocalDate lerData(String texto, LocalDate hoje) {
        String t = texto == null ? "" : texto.strip().toLowerCase(BRASIL);
        if (t.isEmpty() || t.equals("hoje")) {
            return hoje;
        }
        if (t.equals("ontem")) {
            return hoje.minusDays(1);
        }
        try {
            return LocalDate.parse(t, DATA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Data inválida: \"" + texto.strip() + "\". Use dd/mm/aaaa.");
        }
    }

    /** Vazio = mês atual; ou MM/aaaa. */
    public static YearMonth lerMes(String texto, YearMonth atual) {
        if (texto == null || texto.isBlank()) {
            return atual;
        }
        try {
            return YearMonth.parse(texto.strip(), MES);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Mês inválido: \"" + texto.strip() + "\". Use mm/aaaa.");
        }
    }

    /** Aceita o número da lista (1, 2, ...) ou o nome sem acento (alimentacao). */
    public static Categoria lerCategoria(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Informe a categoria.");
        }
        String t = texto.strip();
        Categoria[] todas = Categoria.values();
        if (t.chars().allMatch(Character::isDigit)) {
            int numero = t.length() > 3 ? -1 : Integer.parseInt(t); // evita estouro de int com "999999999999"
            if (numero >= 1 && numero <= todas.length) {
                return todas[numero - 1];
            }
        } else {
            for (Categoria c : todas) {
                if (c.name().equalsIgnoreCase(t) || c.nome().equalsIgnoreCase(t)) {
                    return c;
                }
            }
        }
        throw new IllegalArgumentException("Categoria inválida: \"" + t + "\". Escolha um número de 1 a " + todas.length + ".");
    }

    /** Lê um id de gasto (número inteiro positivo). */
    public static long lerId(String texto) {
        try {
            long id = Long.parseLong(texto == null ? "" : texto.strip());
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException e) {
            // cai na mensagem abaixo
        }
        throw new IllegalArgumentException("Id inválido: informe o número que aparece na listagem.");
    }

    /** 1234.5 vira "R$ 1.234,50". */
    public static String moeda(BigDecimal valor) {
        // DecimalFormat não é thread-safe, por isso criamos um a cada chamada.
        DecimalFormat formato = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(BRASIL));
        return "R$ " + formato.format(valor);
    }

    public static String data(LocalDate data) {
        return DATA.format(data);
    }

    public static String mes(YearMonth mes) {
        return MES.format(mes);
    }
}
