package controlegastos.servico;

import controlegastos.modelo.Categoria;
import controlegastos.modelo.Gasto;
import controlegastos.repositorio.GastoRepositorio;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Regras de negócio: registrar, filtrar e somar gastos.
 * Não sabe nada de console nem de banco; só usa o repositório.
 */
public class GastoServico {

    // Ordem padrão das listagens: por data e, no mesmo dia, por ordem de cadastro.
    private static final Comparator<Gasto> POR_DATA =
            Comparator.comparing(Gasto::data).thenComparingLong(Gasto::id);

    private final GastoRepositorio repositorio;
    private final Clock relogio;

    /**
     * @param relogio de onde vem a data de hoje. Nos testes passamos um relógio
     *                fixo, assim o resultado não muda conforme o dia em que roda.
     */
    public GastoServico(GastoRepositorio repositorio, Clock relogio) {
        this.repositorio = Objects.requireNonNull(repositorio, "repositorio");
        this.relogio = Objects.requireNonNull(relogio, "relogio");
    }

    public Gasto registrar(String descricao, BigDecimal valor, LocalDate data, Categoria categoria) {
        // O construtor do Gasto valida descrição, valor, data nula e categoria.
        Gasto novo = new Gasto(0, descricao, valor, data, categoria);
        if (data.isAfter(hoje())) {
            throw new IllegalArgumentException("A data não pode estar no futuro.");
        }
        return repositorio.salvar(novo);
    }

    public List<Gasto> listarTodos() {
        return repositorio.listarTodos().stream().sorted(POR_DATA).toList();
    }

    public List<Gasto> listarDoMes(YearMonth mes) {
        Objects.requireNonNull(mes, "mes");
        return listarTodos().stream()
                .filter(g -> YearMonth.from(g.data()).equals(mes))
                .toList();
    }

    public List<Gasto> listarPorCategoria(Categoria categoria) {
        Objects.requireNonNull(categoria, "categoria");
        return listarTodos().stream()
                .filter(g -> g.categoria() == categoria)
                .toList();
    }

    /** Soma dos gastos do mês. Sem gastos, devolve 0.00. */
    public BigDecimal totalDoMes(YearMonth mes) {
        return somar(listarDoMes(mes));
    }

    /**
     * Total por categoria no mês, só com as categorias que tiveram gasto,
     * na ordem em que aparecem no enum.
     */
    public Map<Categoria, BigDecimal> totalPorCategoria(YearMonth mes) {
        Map<Categoria, BigDecimal> totais = new EnumMap<>(Categoria.class);
        for (Gasto gasto : listarDoMes(mes)) {
            totais.merge(gasto.categoria(), gasto.valor(), BigDecimal::add);
        }
        return totais;
    }

    public boolean remover(long id) {
        return repositorio.remover(id);
    }

    public LocalDate hoje() {
        return LocalDate.now(relogio);
    }

    private static BigDecimal somar(List<Gasto> gastos) {
        return gastos.stream()
                .map(Gasto::valor)
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }
}
