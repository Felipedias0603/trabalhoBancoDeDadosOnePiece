package onepiece.dao;

import onepiece.modelo.Tripulacao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TripulacaoDao implements Dao<Tripulacao> {

    private static final String SELECT = "SELECT id_tripulacao, nome, navio FROM tripulacoes";

    @Override
    public List<Tripulacao> listar() throws SQLException {
        List<Tripulacao> tripulacoes = new ArrayList<>();
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(SELECT + " ORDER BY id_tripulacao");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tripulacoes.add(montar(rs));
            }
        }
        return tripulacoes;
    }

    @Override
    public Tripulacao buscar(int id) throws SQLException {
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(SELECT + " WHERE id_tripulacao = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        }
    }

    @Override
    public void inserir(Tripulacao t) throws SQLException {
        String sql = "INSERT INTO tripulacoes (nome, navio) VALUES (?, ?)";
        try (Connection con = Conexao.abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, t.nome());
            ps.setString(2, t.navio());
            ps.executeUpdate();
        }
    }

    @Override
    public void atualizar(Tripulacao t) throws SQLException {
        String sql = "UPDATE tripulacoes SET nome = ?, navio = ? WHERE id_tripulacao = ?";
        try (Connection con = Conexao.abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, t.nome());
            ps.setString(2, t.navio());
            ps.setInt(3, t.id());
            ps.executeUpdate();
        }
    }

    @Override
    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM tripulacoes WHERE id_tripulacao = ?";
        try (Connection con = Conexao.abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Tripulacao montar(ResultSet rs) throws SQLException {
        return new Tripulacao(rs.getInt("id_tripulacao"), rs.getString("nome"), rs.getString("navio"));
    }
}
