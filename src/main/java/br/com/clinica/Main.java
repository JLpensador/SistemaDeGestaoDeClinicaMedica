
package br.com.clinica;

import java.util.Scanner;


public class Main {

    public static void main(String[] args) {
System.setOut(new java.io.PrintStream(System.out, true, java.nio.charset.StandardCharsets.UTF_8));

        Scanner scanner = new Scanner(System.in);
        int opcao;

        do {
            System.out.println("\n=================================");
            System.out.println("     SISTEMA DE CLÍNICA MÉDICA");
            System.out.println("=================================");
            System.out.println("1 - Gerenciar Pacientes");
            System.out.println("2 - Gerenciar Médicos");
            System.out.println("3 - Gerenciar Consultas");
            System.out.println("4 - Listar Consultas");
            System.out.println("0 - Sair");
            System.out.println("=================================");
            System.out.print("Escolha uma opção: ");

            while (!scanner.hasNextInt()) {
                System.out.print("Digite uma opção válida: ");
                scanner.next();
            }

            opcao = scanner.nextInt();

            switch (opcao) {
                case 1:
                    System.out.println("Gerenciamento de pacientes será integrado.");
                    break;

                case 2:
                    System.out.println("Gerenciamento de médicos será integrado.");
                    break;

                case 3:
                    System.out.println("Agendamento de consultas será integrado.");
                    break;

                case 4:
                    System.out.println("Listagem de consultas será integrada.");
                    break;

                case 0:
                    System.out.println("Sistema encerrado. Até logo!");
                    break;

                default:
                    System.out.println("Opção inválida. Tente novamente.");
            }

        } while (opcao != 0);

        scanner.close();
    }
}

