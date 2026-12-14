package controlegastos.repositorio;

import controlegastos.modelo.Categoria;
import controlegastos.modelo.Gasto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GastoRepositorioMemoriaTest {

    private final GastoRepositorio repositorio = new GastoRepositorioMemoria();

    private static Gasto novo(String descricao) {
        return new Gasto(0, descricao, BigDecimal.ONE, LocalDate.of(2026, 12, 1), Categoria.OUTROS);
    }

    @Test
    void geraIdsSequenciaisENaoReaproveitaIdRemovido() {
        Gasto a = repositorio.salvar(novo("A"));
        Gasto b = repositorio.salvar(novo("B"));
        repositorio.remover(b.id());
        Gasto c = repositorio.salvar(novo("C"));

        assertEquals(1, a.id());
        assertEquals(2, b.id());
        assertEquals(3, c.id());
    }

    @Test
    void buscaERemove() {
        Gasto salvo = repositorio.salvar(novo("A"));

        assertEquals(salvo, repositorio.buscarPorId(salvo.id()).orElseThrow());
        assertTrue(repositorio.remover(salvo.id()));
        assertFalse(repositorio.remover(salvo.id()));
        assertTrue(repositorio.buscarPorId(salvo.id()).isEmpty());
    }

    @Test
    void listaNaoPodeSerAlteradaPorFora() {
        repositorio.salvar(novo("A"));
        assertThrows(UnsupportedOperationException.class, () -> repositorio.listarTodos().clear());
        assertEquals(1, repositorio.listarTodos().size());
    }

    @Test
    void recusaGastoNuloOuJaSalvo() {
        assertThrows(IllegalArgumentException.class, () -> repositorio.salvar(null));
        Gasto salvo = repositorio.salvar(novo("A"));
        assertThrows(IllegalArgumentException.class, () -> repositorio.salvar(salvo));
    }
}
