package onepiece.dao;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Abre conexões com o MySQL usando os dados do arquivo config.properties. */
public final class Conexao {

    private static final Path ARQUIVO = Path.of("config.properties");
    private static Properties config;

    private Conexao() {
    }

    public static Connection abrir() throws SQLException {
        if (config == null) {
            config = carregar();
        }
        return DriverManager.getConnection(config.getProperty("url"),
                config.getProperty("usuario"), config.getProperty("senha"));
    }

    private static Properties carregar() throws SQLException {
        Properties dados = new Properties();
        try (Reader leitor = Files.newBufferedReader(ARQUIVO)) {
            dados.load(leitor);
        } catch (IOException e) {
            throw new SQLException("Não foi possível ler o config.properties. Copie o "
                    + "config.exemplo.properties com esse nome e coloque a sua senha.", e);
        }
        return dados;
    }
}
