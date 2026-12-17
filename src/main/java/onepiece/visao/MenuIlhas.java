package onepiece.visao;

import onepiece.dao.IlhaDao;
import onepiece.modelo.Ilha;

import java.util.List;

public class MenuIlhas extends MenuCadastro<Ilha> {

    public MenuIlhas(Console console) {
        super(console, "Ilhas", new IlhaDao());
    }

    @Override
    protected String avisoExclusao() {
        return "todas as visitas a esta ilha também serão excluídas.";
    }

    @Override
    protected List<String> colunas() {
        return List.of("Código", "Nome", "Mar", "Descrição");
    }

    @Override
    protected List<String> linha(Ilha i) {
        return List.of(String.valueOf(i.id()), i.nome(), i.mar(), i.descricao());
    }

    @Override
    protected Ilha lerCampos(Ilha atual) {
        boolean novo = atual == null;
        String nome = console.lerTexto("Nome", novo ? null : atual.nome(), 60);
        for (int i = 0; i < Ilha.MARES.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + Ilha.MARES.get(i));
        }
        Long marAtual = novo ? null : Long.valueOf(Ilha.MARES.indexOf(atual.mar()) + 1);
        int mar = (int) console.lerNumero("Número do mar", marAtual, 1, Ilha.MARES.size());
        String descricao = console.lerTexto("Descrição", novo ? null : atual.descricao(), 120);
        return new Ilha(novo ? 0 : atual.id(), nome, Ilha.MARES.get(mar - 1), descricao);
    }
}
