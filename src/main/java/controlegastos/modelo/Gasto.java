package controlegastos.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Um gasto. É um "record": uma classe imutável cujos campos são definidos
 * na própria declaração. O Java gera construtor, getters (id(), valor()...),
 * equals, hashCode e toString automaticamente.
 *
 * @param id        identificador; 0 significa "ainda não foi salvo"
 * @param descricao o que foi comprado (ex.: "Almoço")
 * @param valor     quanto custou, sempre com 2 casas decimais
 * @param data      quando foi gasto
 * @param categoria tipo do gasto
 */
public record Gasto(long id, String descricao, BigDecimal valor, LocalDate data, Categoria categoria) {

    /**
     * Construtor compacto: roda antes de os campos serem atribuídos.
     * É o lugar certo para validar e ajustar os dados, assim nunca
     * existe um Gasto inválido no sistema.
     */
    public Gasto {
        if (id < 0) {
            throw new IllegalArgumentException("O id não pode ser negativo.");
        }
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("A descrição é obrigatória.");
        }
        if (valor == null || valor.signum() <= 0) {
            throw new IllegalArgumentException("O valor deve ser maior que zero.");
        }
        // stripTrailingZeros: 10.500 vira 10.5, então 10.500 é aceito, mas 10.555 não.
        if (valor.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("O valor pode ter no máximo 2 casas decimais.");
        }
        if (data == null) {
            throw new IllegalArgumentException("A data é obrigatória.");
        }
        if (categoria == null) {
            throw new IllegalArgumentException("A categoria é obrigatória.");
        }
        descricao = descricao.strip();
        valor = valor.setScale(2); // 45 vira 45.00 (sem arredondar, já validamos acima)
    }

    /** Devolve uma cópia deste gasto com outro id (records são imutáveis). */
    public Gasto comId(long novoId) {
        return new Gasto(novoId, descricao, valor, data, categoria);
    }
}
