package onepiece.visao;

import onepiece.dao.VisitaDao;
import onepiece.modelo.Visita;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class MenuVisitas extends MenuCadastro<Visita> {

    private final VisitaDao dao;
    private final MenuPiratas piratas;
    private final MenuIlhas ilhas;

    public MenuVisitas(Console console, VisitaDao dao, MenuPiratas piratas, MenuIlhas ilhas) {
        super(console, "Visitas", dao);
        this.dao = dao;
        this.piratas = piratas;
        this.ilhas = ilhas;
    }

    @Override
    protected List<String> colunas() {
        return List.of("Código", "Pirata", "Ilha", "Chegada", "Saída");
    }

    @Override
    protected List<String> linha(Visita v) {
        return List.of(String.valueOf(v.id()), v.nomePirata(), v.nomeIlha(),
                Console.formatar(v.chegada()), Console.formatar(v.saida()));
    }

    @Override
    protected Visita lerCampos(Visita atual) throws SQLException {
        boolean novo = atual == null;
        piratas.listar();
        Integer pirataAtual = novo ? null : Integer.valueOf(atual.idPirata());
        int idPirata = console.lerCodigo("Código do pirata", pirataAtual);
        ilhas.listar();
        Integer ilhaAtual = novo ? null : Integer.valueOf(atual.idIlha());
        int idIlha = console.lerCodigo("Código da ilha", ilhaAtual);
        LocalDate chegada = console.lerData("Data de chegada", novo ? null : atual.chegada());
        LocalDate saida = console.lerDataOpcional("Data de saída", novo ? null : atual.saida());
        LocalDate hoje = LocalDate.now();
        if (chegada.isAfter(hoje) || (saida != null && saida.isAfter(hoje))) {
            System.out.println("As datas não podem ser depois de hoje. Nada foi salvo.");
            return null;
        }
        if (saida != null && saida.isBefore(chegada)) {
            System.out.println("A saída não pode ser antes da chegada. Nada foi salvo.");
            return null;
        }
        Visita visita = new Visita(novo ? 0 : atual.id(), idPirata, null, idIlha, null, chegada, saida);
        if (dao.temConflito(visita)) {
            System.out.println("Esse pirata já estava em uma ilha nesse período. Nada foi salvo.");
            return null;
        }
        return visita;
    }
}
