package onepiece.modelo;

import java.util.List;

public record Ilha(int id, String nome, String mar, String descricao) {

    /** Os mesmos valores aceitos pelo CHECK da tabela ilhas. */
    public static final List<String> MARES = List.of("East Blue", "West Blue", "North Blue",
            "South Blue", "Grand Line", "Calm Belt", "Novo Mundo");
}
