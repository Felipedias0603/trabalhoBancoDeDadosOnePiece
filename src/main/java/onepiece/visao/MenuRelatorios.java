package onepiece.visao;

import onepiece.dao.RelatorioDao;
import onepiece.dao.RelatorioDao.Resultado;
import onepiece.modelo.Relatorio;

import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MenuRelatorios {

    private final Console console;
    private final RelatorioDao dao = new RelatorioDao();

    public MenuRelatorios(Console console) {
        this.console = console;
    }

    public void abrir() {
        Relatorio[] relatorios = Relatorio.values();
        while (true) {
            System.out.println("\n--- Relatórios ---");
            for (Relatorio r : relatorios) {
                System.out.printf("%2d. [%s] %s%n", r.ordinal() + 1, r.getCategoria(), r.getTitulo());
            }
            System.out.println(" 0. Voltar");
            int opcao = console.lerOpcao(relatorios.length);
            if (opcao == 0) {
                return;
            }
            try {
                mostrar(relatorios[opcao - 1]);
            } catch (SQLException e) {
                System.out.println(Erros.traduzir(e));
            }
        }
    }

    private void mostrar(Relatorio relatorio) throws SQLException {
        System.out.println("\n" + relatorio.getDescricao());
        Resultado resultado;
        if (relatorio == Relatorio.CHEGADAS_NO_MES) {
            long mes = console.lerNumero("Mês", null, 1, 12);
            long ano = console.lerNumero("Ano", null, 1, 9999);
            resultado = dao.executar(relatorio, mes, ano);
        } else {
            resultado = dao.executar(relatorio);
        }
        System.out.println();
        console.imprimirTabela(resultado.colunas(), formatar(resultado));
    }

    private List<List<String>> formatar(Resultado resultado) {
        List<List<String>> linhas = new ArrayList<>();
        for (List<Object> valores : resultado.linhas()) {
            List<String> linha = new ArrayList<>();
            for (int c = 0; c < valores.size(); c++) {
                Object valor = valores.get(c);
                if (valor == null) {
                    linha.add("-");
                } else if (valor instanceof Date data) {
                    linha.add(Console.formatar(data.toLocalDate()));
                } else if (valor instanceof Number numero && resultado.colunas().get(c).contains("recompensa")) {
                    linha.add(Console.formatarBerries(numero));
                } else {
                    linha.add(valor.toString());
                }
            }
            linhas.add(linha);
        }
        return linhas;
    }
}
