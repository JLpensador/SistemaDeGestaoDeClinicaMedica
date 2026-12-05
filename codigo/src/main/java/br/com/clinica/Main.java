package br.com.clinica;

import br.com.clinica.persistencia.ConexaoBanco;
import br.com.clinica.servico.ClinicaServico;
import br.com.clinica.ui.Console;
import br.com.clinica.ui.MenuPrincipal;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** Ponto de entrada do sistema de clínica médica (modo console). */
public class Main {

    public static void main(String[] args) {
        PrintStream saida = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        System.setOut(saida);

        Console console = new Console(System.in, saida);
        if (!ConexaoBanco.testarConexao()) {
            console.erro("Sem conexão com o banco agora. O menu abrirá, mas as operações vão falhar "
                    + "até o MySQL estar disponível.");
        }
        new MenuPrincipal(new ClinicaServico(), console).executar();
    }
}
