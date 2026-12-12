package onepiece.modelo;

/** O nome da tripulação vem do JOIN e serve só para exibição. */
public record Pirata(int id, String nome, String funcao, long recompensa,
                     int idTripulacao, String nomeTripulacao) {
}
