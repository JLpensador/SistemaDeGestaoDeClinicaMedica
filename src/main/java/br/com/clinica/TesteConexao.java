package br.com.clinica;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class TesteConexao {

    public static void main(String[] args) {

        System.setOut(new PrintStream(
                System.out, true, StandardCharsets.UTF_8));

        System.out.println("Testando conexão com MySQL...");
        System.out.println("Médico, paciente, consulta e coração.");

        if (ConexaoBanco.testarConexao()) {
            System.out.println("SUCESSO! Conexão realizada com sucesso.");
        } else {
            System.out.println("FALHA! Não foi possível conectar.");
        }
    }
}
