package onepiece.dao;

import onepiece.modelo.Relatorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RelatorioDao {

    /** Cabeçalho e linhas devolvidos por uma consulta qualquer. */
    public record Resultado(List<String> colunas, List<List<Object>> linhas) {
    }

    /** Os parâmetros preenchem, em ordem, os "?" do SQL do relatório. */
    public Resultado executar(Relatorio relatorio, Object... parametros) throws SQLException {
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(relatorio.getSql())) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData dados = rs.getMetaData();
                List<String> colunas = new ArrayList<>();
                for (int c = 1; c <= dados.getColumnCount(); c++) {
                    colunas.add(dados.getColumnLabel(c));
                }
                List<List<Object>> linhas = new ArrayList<>();
                while (rs.next()) {
                    List<Object> linha = new ArrayList<>();
                    for (int c = 1; c <= colunas.size(); c++) {
                        linha.add(rs.getObject(c));
                    }
                    linhas.add(linha);
                }
                return new Resultado(colunas, linhas);
            }
        }
    }
}
