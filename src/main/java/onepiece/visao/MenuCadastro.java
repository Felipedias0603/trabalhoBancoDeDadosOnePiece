package onepiece.visao;

import onepiece.dao.Dao;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Menu de CRUD comum a todas as tabelas. Cada subclasse informa apenas
 * as colunas da listagem e como ler os campos do seu registro.
 */
public abstract class MenuCadastro<T> {

    protected final Console console;
    private final String titulo;
    private final Dao<T> dao;

    protected MenuCadastro(Console console, String titulo, Dao<T> dao) {
        this.console = console;
        this.titulo = titulo;
        this.dao = dao;
    }

    protected abstract List<String> colunas();

    protected abstract List<String> linha(T registro);

    /** Recebe null na inserção. Devolve null se os dados não puderem ser aceitos. */
    protected abstract T lerCampos(T atual) throws SQLException;

    /**
     * Texto mostrado antes de confirmar uma exclusão, dizendo o que o banco
     * apaga junto (ON DELETE CASCADE). Null quando nada mais é apagado.
     */
    protected String avisoExclusao() {
        return null;
    }

    public void abrir() {
        while (true) {
            System.out.println("\n--- " + titulo + " ---");
            System.out.println("1. Listar\n2. Inserir\n3. Atualizar\n4. Excluir\n0. Voltar");
            int opcao = console.lerOpcao(4);
            if (opcao == 0) {
                return;
            }
            System.out.println();
            try {
                switch (opcao) {
                    case 1 -> listar();
                    case 2 -> inserir();
                    case 3 -> atualizar();
                    case 4 -> excluir();
                }
            } catch (SQLException e) {
                System.out.println(Erros.traduzir(e));
            }
        }
    }

    public void listar() throws SQLException {
        imprimir(dao.listar());
    }

    private void inserir() throws SQLException {
        T novo = lerCampos(null);
        if (novo != null) {
            dao.inserir(novo);
            System.out.println("Registro inserido.");
        }
    }

    private void atualizar() throws SQLException {
        listar();
        int id = console.lerCodigo("Código para atualizar", null);
        T atual = dao.buscar(id);
        if (atual == null) {
            System.out.println("Código não encontrado.");
            return;
        }
        System.out.println("Pressione Enter para manter o valor entre colchetes.");
        T alterado = lerCampos(atual);
        if (alterado != null) {
            dao.atualizar(alterado);
            System.out.println("Registro atualizado.");
        }
    }

    private void excluir() throws SQLException {
        listar();
        int id = console.lerCodigo("Código para excluir", null);
        T atual = dao.buscar(id);
        if (atual == null) {
            System.out.println("Código não encontrado.");
            return;
        }
        imprimir(List.of(atual));
        String aviso = avisoExclusao();
        if (aviso != null) {
            System.out.println("ATENÇÃO: " + aviso);
        }
        if (console.confirmar("Confirma a exclusão?")) {
            dao.excluir(id);
            System.out.println("Registro excluído.");
        }
    }

    private void imprimir(List<T> registros) {
        List<List<String>> linhas = new ArrayList<>();
        for (T registro : registros) {
            linhas.add(linha(registro));
        }
        console.imprimirTabela(colunas(), linhas);
    }
}
