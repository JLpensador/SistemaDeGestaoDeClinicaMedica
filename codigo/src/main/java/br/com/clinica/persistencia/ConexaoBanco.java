package br.com.clinica.persistencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Abre conexões JDBC com o MySQL. A configuração vem das variáveis de ambiente
 * {@code DB_URL}, {@code DB_USER} e {@code DB_PASS}, assim nenhuma senha fica no código.
 */
public final class ConexaoBanco {

    private static final String URL_PADRAO =
            "jdbc:mysql://localhost:3306/clinica_np2?serverTimezone=America/Fortaleza";

    private static volatile String url = System.getenv().getOrDefault("DB_URL", URL_PADRAO);
    private static volatile String usuario = System.getenv().getOrDefault("DB_USER", "root");
    private static volatile String senha = System.getenv().getOrDefault("DB_PASS", "");

    private ConexaoBanco() {
    }

    /**
     * Abre uma nova conexão. Quem chama deve fechá-la (try-with-resources).
     *
     * @throws SQLException se o banco estiver indisponível ou as credenciais forem inválidas
     */
    public static Connection obterConexao() throws SQLException {
        DriverManager.setLoginTimeout(5); // evita travar quando o banco está fora do ar
        return DriverManager.getConnection(url, usuario, senha);
    }

    /**
     * Executa {@code SELECT 1} para validar a conexão.
     *
     * @return true se o banco respondeu
     */
    public static boolean testarConexao() {
        try (Connection conexao = obterConexao();
             Statement st = conexao.createStatement();
             ResultSet rs = st.executeQuery("SELECT 1")) {
            if (rs.next()) {
                System.out.println("Conexão com o MySQL realizada com sucesso!");
                return true;
            }
            return false;
        } catch (SQLException e) {
            System.out.println("Erro ao conectar ao MySQL: " + e.getMessage());
            return false;
        }
    }

    /** Troca a configuração (usado nos testes, por exemplo para simular banco indisponível). */
    public static void configurar(String novaUrl, String novoUsuario, String novaSenha) {
        url = novaUrl;
        usuario = novoUsuario;
        senha = novaSenha;
    }

    /** Volta para a configuração das variáveis de ambiente. */
    public static void redefinirPadrao() {
        url = System.getenv().getOrDefault("DB_URL", URL_PADRAO);
        usuario = System.getenv().getOrDefault("DB_USER", "root");
        senha = System.getenv().getOrDefault("DB_PASS", "");
    }
}
