package onepiece.modelo;

import java.time.LocalDate;

/**
 * Passagem de um pirata por uma ilha. Saída nula significa que ele ainda está lá.
 * Os nomes vêm do JOIN e servem só para exibição.
 */
public record Visita(int id, int idPirata, String nomePirata, int idIlha, String nomeIlha,
                     LocalDate chegada, LocalDate saida) {
}
