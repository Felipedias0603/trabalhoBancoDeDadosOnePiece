package onepiece.dao;

import onepiece.modelo.Ilha;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class IlhaDao implements Dao<Ilha> {

    private static final String SELECT = "SELECT id_ilha, nome, mar, descricao FROM ilhas";

    @Override
    public List<Ilha> listar() throws SQLException {
        List<Ilha> ilhas = new ArrayList<>();
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(SELECT + " ORDER BY id_ilha");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ilhas.add(montar(rs));
            }
        }
        return ilhas;
    }

    @Override
    public Ilha buscar(int id) throws SQLException {
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(SELECT + " WHERE id_ilha = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        }
    }

    @Override
    public void inserir(Ilha i) throws SQLException {
        String sql = "INSERT INTO ilhas (nome, mar, descricao) VALUES (?, ?, ?)";
        try (Connection con = Conexao.abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, i);
            ps.executeUpdate();
        }
    }

    @Override
    public void atualizar(Ilha i) throws SQLException {
        String sql = "UPDATE ilhas SET nome = ?, mar = ?, descricao = ? WHERE id_ilha = ?";
        try (Connection con = Conexao.abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, i);
            ps.setInt(4, i.id());
            ps.executeUpdate();
        }
    }

    @Override
    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM ilhas WHERE id_ilha = ?";
        try (Connection con = Conexao.abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void preencher(PreparedStatement ps, Ilha i) throws SQLException {
        ps.setString(1, i.nome());
        ps.setString(2, i.mar());
        ps.setString(3, i.descricao());
    }

    private Ilha montar(ResultSet rs) throws SQLException {
        return new Ilha(rs.getInt("id_ilha"), rs.getString("nome"),
                rs.getString("mar"), rs.getString("descricao"));
    }
}
