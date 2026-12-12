package onepiece.visao;

import java.nio.charset.Charset;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Scanner;

/** Leitura validada do teclado e impressão de tabelas. */
public class Console {

    private static final DateTimeFormatter DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    // Usa a mesma codificação da saída para os acentos digitados no Windows chegarem certos.
    private final Scanner teclado = new Scanner(System.in,
            Charset.forName(System.getProperty("stdout.encoding", Charset.defaultCharset().name())));

    private String ler(String rotulo) {
        System.out.print(rotulo + ": ");
        return teclado.nextLine().trim();
    }

    /** Se houver valor atual, Enter o mantém. Sem valor atual, o campo é obrigatório. */
    public String lerTexto(String rotulo, String atual, int tamanhoMaximo) {
        while (true) {
            String texto = ler(atual == null ? rotulo : rotulo + " [" + atual + "]");
            if (texto.isEmpty() && atual != null) {
                return atual;
            }
            if (texto.isEmpty()) {
                System.out.println("Campo obrigatório.");
            } else if (texto.length() > tamanhoMaximo) {
                System.out.println("Use no máximo " + tamanhoMaximo + " caracteres.");
            } else {
                return texto;
            }
        }
    }

    public long lerNumero(String rotulo, Long atual, long minimo, long maximo) {
        while (true) {
            String texto = ler(atual == null ? rotulo : rotulo + " [" + atual + "]");
            if (texto.isEmpty() && atual != null) {
                return atual;
            }
            try {
                long numero = Long.parseLong(texto);
                if (numero >= minimo && numero <= maximo) {
                    return numero;
                }
            } catch (NumberFormatException e) {
                // cai na mensagem abaixo
            }
            System.out.println("Digite um número inteiro de " + minimo + " a " + maximo + ".");
        }
    }

    public int lerOpcao(int maximo) {
        return (int) lerNumero("Opção", null, 0, maximo);
    }

    public int lerCodigo(String rotulo, Integer atual) {
        return (int) lerNumero(rotulo, atual == null ? null : atual.longValue(), 1, Integer.MAX_VALUE);
    }

    public LocalDate lerData(String rotulo, LocalDate atual) {
        while (true) {
            String dica = atual == null ? " (dd/mm/aaaa)" : " [" + formatar(atual) + "]";
            String texto = ler(rotulo + dica);
            if (texto.isEmpty() && atual != null) {
                return atual;
            }
            LocalDate data = converter(texto);
            if (data != null) {
                return data;
            }
        }
    }

    /** Devolve null quando não há data. Na edição, "-" apaga a data atual. */
    public LocalDate lerDataOpcional(String rotulo, LocalDate atual) {
        while (true) {
            String dica = atual == null ? " (dd/mm/aaaa ou Enter se ainda não saiu)"
                    : " [" + formatar(atual) + "] (- para apagar)";
            String texto = ler(rotulo + dica);
            if (texto.isEmpty()) {
                return atual;
            }
            if (texto.equals("-")) {
                return null;
            }
            LocalDate data = converter(texto);
            if (data != null) {
                return data;
            }
        }
    }

    private LocalDate converter(String texto) {
        try {
            return LocalDate.parse(texto, DATA);
        } catch (DateTimeException e) {
            System.out.println("Data inválida. Use o formato dd/mm/aaaa.");
            return null;
        }
    }

    public boolean confirmar(String pergunta) {
        return ler(pergunta + " (s/n)").equalsIgnoreCase("s");
    }

    public static String formatar(LocalDate data) {
        return data == null ? "-" : data.format(DATA);
    }

    public static String formatarBerries(Number valor) {
        return String.format("%,d", valor.longValue()).replace(',', '.');
    }

    public void imprimirTabela(List<String> colunas, List<List<String>> linhas) {
        if (linhas.isEmpty()) {
            System.out.println("Nenhum registro encontrado.");
            return;
        }
        int[] larguras = new int[colunas.size()];
        for (int c = 0; c < larguras.length; c++) {
            larguras[c] = colunas.get(c).length();
            for (List<String> linha : linhas) {
                larguras[c] = Math.max(larguras[c], linha.get(c).length());
            }
        }
        imprimirLinha(colunas, larguras);
        StringBuilder separador = new StringBuilder();
        for (int largura : larguras) {
            separador.append("-".repeat(largura)).append("  ");
        }
        System.out.println(separador.toString().stripTrailing());
        for (List<String> linha : linhas) {
            imprimirLinha(linha, larguras);
        }
        System.out.println("Total de linhas: " + linhas.size());
    }

    private void imprimirLinha(List<String> valores, int[] larguras) {
        StringBuilder texto = new StringBuilder();
        for (int c = 0; c < larguras.length; c++) {
            texto.append(String.format("%-" + larguras[c] + "s  ", valores.get(c)));
        }
        System.out.println(texto.toString().stripTrailing());
    }
}
