package onepiece.visao;

import onepiece.dao.TripulacaoDao;
import onepiece.modelo.Tripulacao;

import java.util.List;

public class MenuTripulacoes extends MenuCadastro<Tripulacao> {

    public MenuTripulacoes(Console console) {
        super(console, "Tripulações", new TripulacaoDao());
    }

    @Override
    protected String avisoExclusao() {
        return "todos os piratas desta tripulação e as visitas deles também serão excluídos.";
    }

    @Override
    protected List<String> colunas() {
        return List.of("Código", "Nome", "Navio");
    }

    @Override
    protected List<String> linha(Tripulacao t) {
        return List.of(String.valueOf(t.id()), t.nome(), t.navio());
    }

    @Override
    protected Tripulacao lerCampos(Tripulacao atual) {
        boolean novo = atual == null;
        String nome = console.lerTexto("Nome", novo ? null : atual.nome(), 60);
        String navio = console.lerTexto("Navio", novo ? null : atual.navio(), 60);
        return new Tripulacao(novo ? 0 : atual.id(), nome, navio);
    }
}
