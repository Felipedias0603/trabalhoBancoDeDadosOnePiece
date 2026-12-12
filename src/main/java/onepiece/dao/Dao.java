package onepiece.dao;

import java.sql.SQLException;
import java.util.List;

/** Operações de CRUD que toda tabela do sistema oferece. */
public interface Dao<T> {

    List<T> listar() throws SQLException;

    /** Devolve null se não existir registro com esse código. */
    T buscar(int id) throws SQLException;

    void inserir(T registro) throws SQLException;

    void atualizar(T registro) throws SQLException;

    void excluir(int id) throws SQLException;
}
