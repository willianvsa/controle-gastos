package controlegastos.modelo;

/**
 * Categorias de gasto. Um enum é uma lista fechada de valores:
 * o compilador garante que ninguém invente uma categoria que não existe.
 */
public enum Categoria {
    ALIMENTACAO("Alimentação"),
    TRANSPORTE("Transporte"),
    MORADIA("Moradia"),
    SAUDE("Saúde"),
    EDUCACAO("Educação"),
    LAZER("Lazer"),
    OUTROS("Outros");

    private final String nome;

    Categoria(String nome) {
        this.nome = nome;
    }

    /** Nome bonito, com acento, para mostrar na tela. */
    public String nome() {
        return nome;
    }
}
