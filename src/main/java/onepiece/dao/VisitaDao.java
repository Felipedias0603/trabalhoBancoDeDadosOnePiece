package onepiece.dao;

import onepiece.modelo.Visita;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class VisitaDao implements Dao<Visita> {

    private static final String SELECT = """
            SELECT v.id_visita, v.id_pirata, p.nome AS pirata, v.id_ilha, i.nome AS ilha,
                   v.data_chegada, v.data_saida
            FROM visitas v
            INNER JOIN piratas p ON p.id_pirata = v.id_pirata
            INNER JOIN ilhas i ON i.id_ilha = v.id_ilha
            """;

    @Override
    public List<Visita> listar() throws SQLException {
        List<Visita> visitas = new ArrayList<>();
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(SELECT + " ORDER BY v.id_visita");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                visitas.add(montar(rs));
            }
        }
        return visitas;
    }

    @Override
    public Visita buscar(int id) throws SQLException {
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(SELECT + " WHERE v.id_visita = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        }
    }

    /**
     * Diz se o pirata já estava em alguma ilha no período da visita informada.
     * Sair de uma ilha e chegar a outra no mesmo dia é permitido.
     */
    public boolean temConflito(Visita v) throws SQLException {
        String sql = """
                SELECT COUNT(*) FROM visitas
                WHERE id_pirata = ? AND id_visita <> ?
                  AND data_chegada < COALESCE(?, '9999-12-31')
                  AND COALESCE(data_saida, '9999-12-31') > ?
                """;
        try (Connection con = Conexao.abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, v.idPirata());
            ps.setInt(2, v.id());
            ps.setObject(3, v.saida());
            ps.setObject(4, v.chegada());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    @Override
    public void inserir(Visita v) throws SQLException {
        String sql = "INSERT INTO visitas (id_pirata, id_ilha, data_chegada, data_saida) VALUES (?, ?, ?, ?)";
        try (Connection con = Conexao.abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, v);
            ps.executeUpdate();
        }
    }

    @Override
    public void atualizar(Visita v) throws SQLException {
        String sql = """
                UPDATE visitas SET id_pirata = ?, id_ilha = ?, data_chegada = ?, data_saida = ?
                WHERE id_visita = ?
                """;
        try (Connection con = Conexao.abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, v);
            ps.setInt(5, v.id());
            ps.executeUpdate();
        }
    }

    @Override
    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM visitas WHERE id_visita = ?";
        try (Connection con = Conexao.abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void preencher(PreparedStatement ps, Visita v) throws SQLException {
        ps.setInt(1, v.idPirata());
        ps.setInt(2, v.idIlha());
        ps.setObject(3, v.chegada());
        ps.setObject(4, v.saida());
    }

    private Visita montar(ResultSet rs) throws SQLException {
        return new Visita(rs.getInt("id_visita"), rs.getInt("id_pirata"), rs.getString("pirata"),
                rs.getInt("id_ilha"), rs.getString("ilha"),
                rs.getObject("data_chegada", LocalDate.class), rs.getObject("data_saida", LocalDate.class));
    }
}
