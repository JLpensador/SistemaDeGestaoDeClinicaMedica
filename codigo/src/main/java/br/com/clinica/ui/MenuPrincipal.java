package br.com.clinica.ui;

import br.com.clinica.modelo.Consulta;
import br.com.clinica.modelo.Medico;
import br.com.clinica.modelo.Paciente;
import br.com.clinica.modelo.Pessoa;
import br.com.clinica.modelo.StatusConsulta;
import br.com.clinica.relatorio.RelatorioEmSegundoPlano;
import br.com.clinica.relatorio.ResumoConsultas;
import br.com.clinica.servico.ClinicaException;
import br.com.clinica.servico.ClinicaServico;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

/**
 * Interface de texto (menu). Só lê/mostra dados: toda regra fica em {@link ClinicaServico}.
 * Qualquer erro previsto é mostrado e o menu continua, sem encerrar o programa.
 */
public class MenuPrincipal {

    /** Ação de menu que pode falhar com {@link ClinicaException}. */
    @FunctionalInterface
    private interface Acao {
        void executar() throws ClinicaException;
    }

    private final ClinicaServico servico;
    private final Console console;

    public MenuPrincipal(ClinicaServico servico, Console console) {
        this.servico = servico;
        this.console = console;
    }

    /** Laço do menu principal; termina ao escolher 0 (ou quando a entrada acaba). */
    public void executar() {
        try {
            int opcao;
            do {
                console.mensagem("\n=================================");
                console.mensagem("     SISTEMA DE CLÍNICA MÉDICA");
                console.mensagem("=================================");
                console.mensagem("1) Pacientes");
                console.mensagem("2) Médicos");
                console.mensagem("3) Consultas");
                console.mensagem("4) Relatórios/consultas");
                console.mensagem("0) Sair");
                opcao = console.lerOpcao("Escolha uma opção: ", 0, 4);
                switch (opcao) {
                    case 1 -> menuPacientes();
                    case 2 -> menuMedicos();
                    case 3 -> menuConsultas();
                    case 4 -> menuRelatorios();
                    default -> console.mensagem("Sistema encerrado. Até logo!");
                }
            } while (opcao != 0);
        } catch (EntradaEncerradaException e) {
            console.mensagem("\nEntrada encerrada. Até logo!");
        }
    }

    // ------------------------------------------------------------------ pacientes

    private void menuPacientes() {
        int opcao;
        do {
            console.mensagem("\n--- PACIENTES ---");
            console.mensagem("1) Cadastrar  2) Listar  3) Buscar por id  4) Atualizar  5) Excluir  0) Voltar");
            opcao = console.lerOpcao("Opção: ", 0, 5);
            switch (opcao) {
                case 1 -> seguro(this::cadastrarPaciente);
                case 2 -> seguro(() -> imprimirPacientes(servico.listarPacientes()));
                case 3 -> seguro(() -> imprimirPacientes(
                        List.of(servico.buscarPaciente(console.lerId("Id do paciente: ")))));
                case 4 -> seguro(this::atualizarPaciente);
                case 5 -> seguro(this::excluirPaciente);
                default -> { }
            }
        } while (opcao != 0);
    }

    private void cadastrarPaciente() throws ClinicaException {
        String nome = console.ler("Nome completo: ", Pessoa::validarNome);
        LocalDate nascimento = console.ler("Data de nascimento (dd/MM/aaaa): ",
                t -> Paciente.validarDataNascimento(Console.converterData(t)));
        String telefone = console.ler("Telefone: ", Paciente::validarTelefone);
        long id = servico.cadastrarPaciente(nome, nascimento, telefone);
        console.mensagem("Paciente cadastrado com id " + id + ".");
    }

    private void atualizarPaciente() throws ClinicaException {
        Paciente atual = servico.buscarPaciente(console.lerId("Id do paciente: "));
        console.mensagem("(Enter mantém o valor atual)");
        String nome = console.lerOpcional("Nome [" + atual.getNome() + "]: ", Pessoa::validarNome)
                .orElse(atual.getNome());
        LocalDate nasc = console.lerOpcional(
                "Nascimento [" + atual.getDataNascimento().format(Console.FORMATO_DATA) + "]: ",
                t -> Paciente.validarDataNascimento(Console.converterData(t))).orElse(atual.getDataNascimento());
        String tel = console.lerOpcional("Telefone [" + atual.getTelefone() + "]: ", Paciente::validarTelefone)
                .orElse(atual.getTelefone());
        servico.atualizarPaciente(atual.getId(), nome, nasc, tel);
        console.mensagem("Paciente atualizado.");
    }

    private void excluirPaciente() throws ClinicaException {
        long id = console.lerId("Id do paciente a excluir: ");
        Paciente p = servico.buscarPaciente(id);
        if (console.confirmar("Excluir " + p.getNome() + "?")) {
            servico.excluirPaciente(id);
            console.mensagem("Paciente excluído.");
        } else {
            console.mensagem("Operação cancelada.");
        }
    }

    private void imprimirPacientes(List<Paciente> lista) {
        if (lista.isEmpty()) {
            console.mensagem("Nenhum paciente cadastrado.");
            return;
        }
        console.saida().printf("%-5s %-32s %-12s %s%n", "ID", "NOME", "NASCIMENTO", "TELEFONE");
        for (Paciente p : lista) {
            console.saida().printf("%-5d %-32s %-12s %s%n", p.getId(), cortar(p.getNome(), 32),
                    p.getDataNascimento().format(Console.FORMATO_DATA), p.getTelefone());
        }
    }

    // --------------------------------------------------------------------- médicos

    private void menuMedicos() {
        int opcao;
        do {
            console.mensagem("\n--- MÉDICOS ---");
            console.mensagem("1) Cadastrar  2) Listar  3) Buscar por id  4) Atualizar  5) Excluir  0) Voltar");
            opcao = console.lerOpcao("Opção: ", 0, 5);
            switch (opcao) {
                case 1 -> seguro(this::cadastrarMedico);
                case 2 -> seguro(() -> imprimirMedicos(servico.listarMedicos()));
                case 3 -> seguro(() -> imprimirMedicos(
                        List.of(servico.buscarMedico(console.lerId("Id do médico: ")))));
                case 4 -> seguro(this::atualizarMedico);
                case 5 -> seguro(this::excluirMedico);
                default -> { }
            }
        } while (opcao != 0);
    }

    private void cadastrarMedico() throws ClinicaException {
        String nome = console.ler("Nome: ", Pessoa::validarNome);
        String esp = console.ler("Especialidade: ", Medico::validarEspecialidade);
        String crm = console.ler("CRM (fictício): ", Medico::validarCrm);
        long id = servico.cadastrarMedico(nome, esp, crm);
        console.mensagem("Médico cadastrado com id " + id + ".");
    }

    private void atualizarMedico() throws ClinicaException {
        Medico atual = servico.buscarMedico(console.lerId("Id do médico: "));
        console.mensagem("(Enter mantém o valor atual)");
        String nome = console.lerOpcional("Nome [" + atual.getNome() + "]: ", Pessoa::validarNome)
                .orElse(atual.getNome());
        String esp = console.lerOpcional("Especialidade [" + atual.getEspecialidade() + "]: ",
                Medico::validarEspecialidade).orElse(atual.getEspecialidade());
        String crm = console.lerOpcional("CRM [" + atual.getCrm() + "]: ", Medico::validarCrm)
                .orElse(atual.getCrm());
        servico.atualizarMedico(atual.getId(), nome, esp, crm);
        console.mensagem("Médico atualizado.");
    }

    private void excluirMedico() throws ClinicaException {
        long id = console.lerId("Id do médico a excluir: ");
        Medico m = servico.buscarMedico(id);
        if (console.confirmar("Excluir " + m.getNome() + "?")) {
            servico.excluirMedico(id);
            console.mensagem("Médico excluído.");
        } else {
            console.mensagem("Operação cancelada.");
        }
    }

    private void imprimirMedicos(List<Medico> lista) {
        if (lista.isEmpty()) {
            console.mensagem("Nenhum médico cadastrado.");
            return;
        }
        console.saida().printf("%-5s %-30s %-22s %s%n", "ID", "NOME", "ESPECIALIDADE", "CRM");
        for (Medico m : lista) {
            console.saida().printf("%-5d %-30s %-22s %s%n", m.getId(), cortar(m.getNome(), 30),
                    cortar(m.getEspecialidade(), 22), m.getCrm());
        }
    }

    // ------------------------------------------------------------------- consultas

    private void menuConsultas() {
        int opcao;
        do {
            console.mensagem("\n--- CONSULTAS ---");
            console.mensagem("1) Agendar  2) Listar todas  3) Marcar como REALIZADA  4) Cancelar  5) Excluir  0) Voltar");
            opcao = console.lerOpcao("Opção: ", 0, 5);
            switch (opcao) {
                case 1 -> seguro(this::agendarConsulta);
                case 2 -> seguro(() -> imprimirConsultas(servico.listarConsultas()));
                case 3 -> seguro(() -> {
                    servico.realizarConsulta(console.lerId("Id da consulta: "));
                    console.mensagem("Consulta marcada como REALIZADA.");
                });
                case 4 -> seguro(() -> {
                    servico.cancelarConsulta(console.lerId("Id da consulta: "));
                    console.mensagem("Consulta CANCELADA. O horário do médico foi liberado.");
                });
                case 5 -> seguro(this::excluirConsulta);
                default -> { }
            }
        } while (opcao != 0);
    }

    private void agendarConsulta() throws ClinicaException {
        long pacienteId = console.lerId("Id do paciente: ");
        servico.buscarPaciente(pacienteId); // falha cedo se não existir
        long medicoId = console.lerId("Id do médico: ");
        servico.buscarMedico(medicoId);
        var dataHora = console.ler("Data e hora (dd/MM/aaaa HH:mm): ", Console::converterDataHora);
        long id = servico.agendarConsulta(pacienteId, medicoId, dataHora);
        console.mensagem("Consulta agendada com id " + id + ".");
    }

    private void excluirConsulta() throws ClinicaException {
        long id = console.lerId("Id da consulta a excluir: ");
        if (console.confirmar("Excluir definitivamente a consulta " + id + "?")) {
            servico.excluirConsulta(id);
            console.mensagem("Consulta excluída.");
        } else {
            console.mensagem("Operação cancelada.");
        }
    }

    private void imprimirConsultas(List<Consulta> lista) {
        if (lista.isEmpty()) {
            console.mensagem("Nenhuma consulta encontrada.");
            return;
        }
        console.saida().printf("%-5s %-17s %-26s %-36s %s%n", "ID", "DATA/HORA", "PACIENTE", "MÉDICO", "STATUS");
        for (Consulta c : lista) {
            console.saida().printf("%-5d %-17s %-26s %-36s %s%n", c.getId(),
                    c.getDataHora().format(Console.FORMATO_DATA_HORA), cortar(c.getPaciente().getNome(), 26),
                    cortar(c.getMedico().getNome() + " (" + c.getMedico().getEspecialidade() + ")", 36),
                    c.getStatus());
        }
    }

    // ------------------------------------------------------------------ relatórios

    private void menuRelatorios() {
        int opcao;
        do {
            console.mensagem("\n--- RELATÓRIOS / CONSULTAS ---");
            console.mensagem("1) Consultas de um paciente  2) Consultas de um médico  3) Consultas por status");
            console.mensagem("4) Resumo em segundo plano (thread)  0) Voltar");
            opcao = console.lerOpcao("Opção: ", 0, 4);
            switch (opcao) {
                case 1 -> seguro(() -> imprimirConsultas(
                        servico.listarConsultasPorPaciente(console.lerId("Id do paciente: "))));
                case 2 -> seguro(() -> imprimirConsultas(
                        servico.listarConsultasPorMedico(console.lerId("Id do médico: "))));
                case 3 -> seguro(this::consultasPorStatus);
                case 4 -> seguro(this::resumoEmSegundoPlano);
                default -> { }
            }
        } while (opcao != 0);
    }

    private void consultasPorStatus() throws ClinicaException {
        StatusConsulta[] valores = StatusConsulta.values();
        for (int i = 0; i < valores.length; i++) {
            console.mensagem((i + 1) + ") " + valores[i]);
        }
        int escolha = console.lerOpcao("Status: ", 1, valores.length);
        imprimirConsultas(servico.listarConsultasPorStatus(valores[escolha - 1]));
    }

    private void resumoEmSegundoPlano() throws ClinicaException {
        List<Consulta> todas = servico.listarConsultas(); // leitura do banco na thread principal
        try (RelatorioEmSegundoPlano relatorio = new RelatorioEmSegundoPlano()) {
            Future<ResumoConsultas> futuro = relatorio.gerar(todas, 1500);
            console.mensagem("Relatório sendo gerado em segundo plano; a thread principal segue livre");
            console.saida().print("Aguardando");
            while (!futuro.isDone()) {
                console.saida().print(".");
                Thread.sleep(300);
            }
            console.mensagem("");
            ResumoConsultas r = futuro.get();
            console.mensagem("Gerado pela thread: " + r.threadExecutora());
            console.mensagem("Total de consultas: " + r.total());
            r.porStatus().forEach((status, qtd) -> console.mensagem("  " + status + ": " + qtd));
            console.mensagem("Por médico:");
            r.porMedico().forEach((nome, qtd) -> console.mensagem("  " + nome + ": " + qtd));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ClinicaException("Relatório interrompido.", e);
        } catch (ExecutionException e) {
            throw new ClinicaException("Falha ao gerar o relatório: " + e.getCause().getMessage(), e);
        }
    }

    // ----------------------------------------------------------------------- apoio

    /** Executa a ação e mostra qualquer erro previsto sem derrubar o programa. */
    private void seguro(Acao acao) {
        try {
            acao.executar();
        } catch (ClinicaException | IllegalArgumentException e) {
            console.erro(e.getMessage());
        }
    }

    private static String cortar(String texto, int max) {
        return texto.length() <= max ? texto : texto.substring(0, max - 1) + "…";
    }
}
