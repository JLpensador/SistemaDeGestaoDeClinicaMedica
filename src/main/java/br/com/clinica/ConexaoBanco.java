package br.com.clinica;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Gerencia a conexão com o banco de dados MySQL.
 */
public class ConexaoBanco {

    private static final String URL =
            System.getenv().getOrDefault(
                    "DB_URL",
                    "jdbc:mysql://localhost:3306/clinica_np2?serverTimezone=America/Fortaleza"
            );

    private static final String USUARIO =
            System.getenv().getOrDefault("DB_USER", "root");

    private static final String SENHA =
            System.getenv().getOrDefault("DB_PASS", "");

    public static Connection obterConexao() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }

    public static boolean testarConexao() {
        try (Connection conexao = obterConexao()) {
            System.out.println("Conexão com o MySQL realizada com sucesso!");
            return true;
        } catch (SQLException e) {
            System.out.println("Erro ao conectar ao MySQL: " + e.getMessage());
            return false;
        }
    }
}
