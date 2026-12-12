package onepiece.dao;

import onepiece.modelo.Pirata;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PirataDao implements Dao<Pirata> {

    private static final String SELECT = """
            SELECT p.id_pirata, p.nome, p.funcao, p.recompensa, p.id_tripulacao, t.nome AS tripulacao
            FROM piratas p
            INNER JOIN tripulacoes t ON t.id_tripulacao = p.id_tripulacao
            """;

    @Override
    public List<Pirata> listar() throws SQLException {
        List<Pirata> piratas = new ArrayList<>();
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(SELECT + " ORDER BY p.id_pirata");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                piratas.add(montar(rs));
            }
        }
        return piratas;
    }

    @Override
    public Pirata buscar(int id) throws SQLException {
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(SELECT + " WHERE p.id_pirata = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        }
    }

    @Override
    public void inserir(Pirata p) throws SQLException {
        String sql = "INSERT INTO piratas (nome, funcao, recompensa, id_tripulacao) VALUES (?, ?, ?, ?)";
        try (Connection con = Conexao.abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, p);
            ps.executeUpdate();
        }
    }

    @Override
    public void atualizar(Pirata p) throws SQLException {
        String sql = """
                UPDATE piratas SET nome = ?, funcao = ?, recompensa = ?, id_tripulacao = ?
                WHERE id_pirata = ?
                """;
        try (Connection con = Conexao.abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, p);
            ps.setInt(5, p.id());
            ps.executeUpdate();
        }
    }

    @Override
    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM piratas WHERE id_pirata = ?";
        try (Connection con = Conexao.abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void preencher(PreparedStatement ps, Pirata p) throws SQLException {
        ps.setString(1, p.nome());
        ps.setString(2, p.funcao());
        ps.setLong(3, p.recompensa());
        ps.setInt(4, p.idTripulacao());
    }

    private Pirata montar(ResultSet rs) throws SQLException {
        return new Pirata(rs.getInt("id_pirata"), rs.getString("nome"), rs.getString("funcao"),
                rs.getLong("recompensa"), rs.getInt("id_tripulacao"), rs.getString("tripulacao"));
    }
}
