package controlegastos.repositorio;

import controlegastos.modelo.Gasto;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Guarda os gastos num Map em memória. Os dados somem quando o programa fecha. */
public class GastoRepositorioMemoria implements GastoRepositorio {

    // LinkedHashMap mantém a ordem de inserção.
    private final Map<Long, Gasto> gastos = new LinkedHashMap<>();
    private long ultimoId = 0;

    @Override
    public Gasto salvar(Gasto gasto) {
        if (gasto == null) {
            throw new IllegalArgumentException("O gasto não pode ser nulo.");
        }
        if (gasto.id() != 0) {
            throw new IllegalArgumentException("Só é possível salvar gastos novos (id 0).");
        }
        Gasto salvo = gasto.comId(++ultimoId);
        gastos.put(salvo.id(), salvo);
        return salvo;
    }

    @Override
    public List<Gasto> listarTodos() {
        return List.copyOf(gastos.values()); // cópia imutável: quem chama não mexe no Map
    }

    @Override
    public Optional<Gasto> buscarPorId(long id) {
        return Optional.ofNullable(gastos.get(id));
    }

    @Override
    public boolean remover(long id) {
        return gastos.remove(id) != null;
    }
}
