package onepiece.visao;

import onepiece.dao.PirataDao;
import onepiece.modelo.Pirata;

import java.sql.SQLException;
import java.util.List;

public class MenuPiratas extends MenuCadastro<Pirata> {

    private static final long RECOMPENSA_MAXIMA = 1_000_000_000_000L;

    private final MenuTripulacoes tripulacoes;

    public MenuPiratas(Console console, MenuTripulacoes tripulacoes) {
        super(console, "Piratas", new PirataDao());
        this.tripulacoes = tripulacoes;
    }

    @Override
    protected String avisoExclusao() {
        return "todas as visitas deste pirata também serão excluídas.";
    }

    @Override
    protected List<String> colunas() {
        return List.of("Código", "Nome", "Função", "Recompensa", "Tripulação");
    }

    @Override
    protected List<String> linha(Pirata p) {
        return List.of(String.valueOf(p.id()), p.nome(), p.funcao(),
                Console.formatarBerries(p.recompensa()), p.nomeTripulacao());
    }

    @Override
    protected Pirata lerCampos(Pirata atual) throws SQLException {
        boolean novo = atual == null;
        String nome = console.lerTexto("Nome", novo ? null : atual.nome(), 60);
        String funcao = console.lerTexto("Função", novo ? null : atual.funcao(), 40);
        Long recompensaAtual = novo ? null : Long.valueOf(atual.recompensa());
        long recompensa = console.lerNumero("Recompensa em berries", recompensaAtual, 0, RECOMPENSA_MAXIMA);
        tripulacoes.listar();
        Integer tripulacaoAtual = novo ? null : Integer.valueOf(atual.idTripulacao());
        int idTripulacao = console.lerCodigo("Código da tripulação", tripulacaoAtual);
        return new Pirata(novo ? 0 : atual.id(), nome, funcao, recompensa, idTripulacao, null);
    }
}
