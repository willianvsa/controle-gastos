package controlegastos.repositorio;

import controlegastos.modelo.Gasto;

import java.util.List;
import java.util.Optional;

/**
 * Onde os gastos ficam guardados. É uma interface: diz O QUE dá para fazer,
 * não COMO. Hoje a implementação guarda em memória; na etapa 2 vai existir
 * outra que guarda em arquivo/banco, e o resto do programa nem percebe a troca.
 */
public interface GastoRepositorio {

    /** Salva um gasto novo (id 0) e devolve o gasto com o id gerado. */
    Gasto salvar(Gasto gasto);

    List<Gasto> listarTodos();

    Optional<Gasto> buscarPorId(long id);

    /** @return true se existia e foi removido */
    boolean remover(long id);
}
