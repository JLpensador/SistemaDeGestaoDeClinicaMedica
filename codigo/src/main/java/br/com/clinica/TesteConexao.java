package br.com.clinica;

import br.com.clinica.persistencia.ConexaoBanco;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** Executa SELECT 1 para validar a conexão com o MySQL antes de usar o sistema. */
public class TesteConexao {

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.out.println("Testando conexão com MySQL...");
        if (ConexaoBanco.testarConexao()) {
            System.out.println("SUCESSO! Conexão realizada com sucesso.");
        } else {
            System.out.println("FALHA! Não foi possível conectar.");
        }
    }
}
