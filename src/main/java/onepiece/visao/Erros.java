package onepiece.visao;

import java.sql.SQLException;

/** Traduz os erros mais comuns do MySQL para o usuário. */
public final class Erros {

    private Erros() {
    }

    public static String traduzir(SQLException e) {
        return switch (e.getErrorCode()) {
            case 1045 -> "Usuário ou senha do MySQL incorretos. Confira o config.properties.";
            case 1049, 1146 -> "Banco não encontrado. Execute os scripts da pasta sql.";
            case 1062 -> "Já existe um registro com esses dados.";
            case 1451 -> "Não dá para excluir: existem registros ligados a este.";
            case 1452 -> "O código informado não existe na tabela relacionada.";
            case 3819 -> "Os valores informados não respeitam as regras do banco.";
            default -> "Erro no banco de dados: " + e.getMessage();
        };
    }
}
