package br.com.clinica;

import br.com.clinica.modelo.Consulta;
import br.com.clinica.modelo.StatusConsulta;
import br.com.clinica.persistencia.ConexaoBanco;
import br.com.clinica.servico.ClinicaException;
import br.com.clinica.servico.ClinicaServico;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes de integração dos casos T01 a T11 contra o MySQL real.
 * Se o banco não estiver acessível, os testes são ignorados (não falham).
 * Cada teste apaga apenas os registros que ele mesmo criou.
 */
class ClinicaServicoIntegracaoTest {

    private final ClinicaServico servico = new ClinicaServico();
    private final List<Long> consultasCriadas = new ArrayList<>();
    private final List<Long> pacientesCriados = new ArrayList<>();
    private final List<Long> medicosCriados = new ArrayList<>();
    private final String sufixo = String.valueOf(System.nanoTime());

    @BeforeEach
    void exigirBanco() {
        ConexaoBanco.redefinirPadrao();
        Assumptions.assumeTrue(ConexaoBanco.testarConexao(), "MySQL indisponível: teste ignorado");
    }

    @AfterEach
    void limpar() throws ClinicaException {
        ConexaoBanco.redefinirPadrao();
        for (long id : consultasCriadas) {
            try { servico.excluirConsulta(id); } catch (ClinicaException ignorado) { }
        }
        for (long id : pacientesCriados) {
            try { servico.excluirPaciente(id); } catch (ClinicaException ignorado) { }
        }
        for (long id : medicosCriados) {
            try { servico.excluirMedico(id); } catch (ClinicaException ignorado) { }
        }
    }

    private long novoPaciente() throws ClinicaException {
        long id = servico.cadastrarPaciente("Paciente Teste " + sufixo, LocalDate.of(2000, 1, 1), "(85) 90000-0000");
        pacientesCriados.add(id);
        return id;
    }

    private long novoMedico(String crm) throws ClinicaException {
        long id = servico.cadastrarMedico("Médico Teste " + sufixo, "Clínica Geral", crm + sufixo);
        medicosCriados.add(id);
        return id;
    }

    private long agendar(long pac, long med, LocalDateTime quando) throws ClinicaException {
        long id = servico.agendarConsulta(pac, med, quando);
        consultasCriadas.add(id);
        return id;
    }

    private LocalDateTime futuro() {
        return LocalDateTime.now().plusDays(30).withHour(9).withMinute(0).withSecond(0).withNano(0);
    }

    @Test
    void t01_t09_cadastrarListarEAtualizarPaciente() throws ClinicaException {
        long id = novoPaciente();
        assertTrue(servico.listarPacientes().stream().anyMatch(p -> p.getId() == id));
        servico.atualizarPaciente(id, "Paciente Teste " + sufixo, LocalDate.of(2000, 1, 1), "(85) 91111-2222");
        assertEquals("(85) 91111-2222", servico.buscarPaciente(id).getTelefone());
    }

    @Test
    void t02_crmDuplicadoERecusado() throws ClinicaException {
        novoMedico("CRM-DUP-");
        ClinicaException e = assertThrows(ClinicaException.class,
                () -> servico.cadastrarMedico("Outro Médico", "Pediatria", "CRM-DUP-" + sufixo));
        assertTrue(e.getMessage().contains("CRM"));
    }

    @Test
    void t04_agendarConsultaValida() throws ClinicaException {
        long pac = novoPaciente();
        long med = novoMedico("CRM-T04-");
        long id = agendar(pac, med, futuro());
        Consulta c = servico.listarConsultasPorMedico(med).stream().filter(x -> x.getId() == id).findFirst().orElseThrow();
        assertEquals(pac, c.getPaciente().getId());
        assertEquals(StatusConsulta.AGENDADA, c.getStatus());
    }

    @Test
    void t05_pacienteInexistenteERecusado() throws ClinicaException {
        long med = novoMedico("CRM-T05-");
        assertThrows(ClinicaException.class, () -> servico.agendarConsulta(999_999_999L, med, futuro()));
    }

    @Test
    void t06_t07_conflitoDeHorarioECancelamentoLiberaHorario() throws ClinicaException {
        long pac = novoPaciente();
        long med = novoMedico("CRM-T06-");
        LocalDateTime quando = futuro();
        long primeira = agendar(pac, med, quando);

        ClinicaException e = assertThrows(ClinicaException.class, () -> servico.agendarConsulta(pac, med, quando));
        assertTrue(e.getMessage().contains("Conflito"));

        servico.cancelarConsulta(primeira);
        agendar(pac, med, quando); // T07: horário liberado
    }

    @Test
    void t08_listarPorPacienteEMedicoTrazNomes() throws ClinicaException {
        long pac = novoPaciente();
        long med = novoMedico("CRM-T08-");
        agendar(pac, med, futuro());
        assertEquals(1, servico.listarConsultasPorPaciente(pac).size());
        assertEquals("Médico Teste " + sufixo, servico.listarConsultasPorMedico(med).get(0).getMedico().getNome());
    }

    @Test
    void t10_excluirPacienteComConsultaERecusado() throws ClinicaException {
        long pac = novoPaciente();
        long med = novoMedico("CRM-T10-");
        agendar(pac, med, futuro());
        ClinicaException e = assertThrows(ClinicaException.class, () -> servico.excluirPaciente(pac));
        assertTrue(e.getMessage().contains("consultas vinculadas"));
        assertEquals(pac, servico.buscarPaciente(pac).getId()); // continua existindo
    }

    @Test
    void statusFinalizadoNaoPodeSerAlterado() throws ClinicaException {
        long pac = novoPaciente();
        long med = novoMedico("CRM-ST-");
        long id = agendar(pac, med, futuro());
        servico.realizarConsulta(id);
        assertThrows(ClinicaException.class, () -> servico.cancelarConsulta(id));
        assertFalse(servico.listarConsultasPorStatus(StatusConsulta.REALIZADA).isEmpty());
    }

    @Test
    void t11_bancoIndisponivelNaoEncerraAbruptamente() {
        ConexaoBanco.configurar("jdbc:mysql://127.0.0.1:1/clinica_np2", "x", "y");
        ClinicaException e = assertThrows(ClinicaException.class, servico::listarPacientes);
        assertTrue(e.getMessage().toLowerCase().contains("indisponível")
                || e.getMessage().toLowerCase().contains("erro no banco"), e.getMessage());
    }
}
