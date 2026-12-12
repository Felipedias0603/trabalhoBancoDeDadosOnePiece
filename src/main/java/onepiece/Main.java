package onepiece;

import onepiece.dao.Conexao;
import onepiece.dao.VisitaDao;
import onepiece.visao.Console;
import onepiece.visao.Erros;
import onepiece.visao.MenuIlhas;
import onepiece.visao.MenuPiratas;
import onepiece.visao.MenuRelatorios;
import onepiece.visao.MenuTripulacoes;
import onepiece.visao.MenuVisitas;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.NoSuchElementException;

public class Main {

    public static void main(String[] args) {
        try (Connection con = Conexao.abrir()) {
            System.out.println("Conectado ao banco " + con.getCatalog() + ".");
        } catch (SQLException e) {
            System.out.println(Erros.traduzir(e));
            return;
        }
        try {
            menuPrincipal();
        } catch (NoSuchElementException e) {
            // a entrada foi fechada (Ctrl+Z ou Ctrl+D): encerra normalmente
        }
        System.out.println("\nAté a próxima!");
    }

    private static void menuPrincipal() {
        Console console = new Console();
        MenuTripulacoes tripulacoes = new MenuTripulacoes(console);
        MenuPiratas piratas = new MenuPiratas(console, tripulacoes);
        MenuIlhas ilhas = new MenuIlhas(console);
        MenuVisitas visitas = new MenuVisitas(console, new VisitaDao(), piratas, ilhas);
        MenuRelatorios relatorios = new MenuRelatorios(console);

        while (true) {
            System.out.println("\n===== ONE PIECE: DIÁRIO DE BORDO =====");
            System.out.println("1. Tripulações\n2. Piratas\n3. Ilhas\n4. Visitas\n5. Relatórios\n0. Sair");
            switch (console.lerOpcao(5)) {
                case 1 -> tripulacoes.abrir();
                case 2 -> piratas.abrir();
                case 3 -> ilhas.abrir();
                case 4 -> visitas.abrir();
                case 5 -> relatorios.abrir();
                default -> {
                    return;
                }
            }
        }
    }
}
