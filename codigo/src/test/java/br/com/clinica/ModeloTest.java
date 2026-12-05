package br.com.clinica;

import br.com.clinica.modelo.Consulta;
import br.com.clinica.modelo.Medico;
import br.com.clinica.modelo.Paciente;
import br.com.clinica.modelo.StatusConsulta;
import br.com.clinica.relatorio.RelatorioEmSegundoPlano;
import br.com.clinica.relatorio.ResumoConsultas;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Testes de unidade das regras do modelo (não precisam de banco de dados). */
class ModeloTest {

    private final Paciente paciente = new Paciente(1, "Maria Fictícia", LocalDate.of(1990, 5, 10), "(85) 90000-0001");
    private final Medico medico = new Medico(1, "Dra. Ana Exemplo", "Cardiologia", "crm-teste-001");

    @Test
    void t03_nomeVazioERejeitado() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new Paciente(0, "   ", LocalDate.of(1990, 1, 1), "85 90000-0001"));
        assertTrue(e.getMessage().contains("nome"));
    }

    @Test
    void pacienteRejeitaDataFuturaETelefoneInvalido() {
        assertThrows(IllegalArgumentException.class,
                () -> new Paciente(0, "Fulano", LocalDate.now().plusDays(1), "85 90000-0001"));
        assertThrows(IllegalArgumentException.class,
                () -> new Paciente(0, "Fulano", LocalDate.of(1990, 1, 1), "abc"));
        assertThrows(IllegalArgumentException.class,
                () -> new Paciente(0, "Fulano", LocalDate.of(1990, 1, 1), "123"));
    }

    @Test
    void t09_atualizarTelefoneNoObjeto() {
        paciente.atualizarTelefone("(85) 98888-7777");
        assertEquals("(85) 98888-7777", paciente.getTelefone());
    }

    @Test
    void medicoNormalizaCrmParaMaiusculas() {
        assertEquals("CRM-TESTE-001", medico.getCrm());
        assertThrows(IllegalArgumentException.class, () -> new Medico(0, "Dr. X", "", "CRM-1"));
        assertThrows(IllegalArgumentException.class, () -> new Medico(0, "Dr. X", "Clínica", " "));
    }

    @Test
    void consultaNovaNasceAgendadaECancelarLiberaHorario() {
        Consulta c = new Consulta(0, paciente, medico, LocalDateTime.now().plusDays(1));
        assertEquals(StatusConsulta.AGENDADA, c.getStatus());
        assertTrue(c.estaAtiva());
        c.cancelar();
        assertEquals(StatusConsulta.CANCELADA, c.getStatus());
        assertTrue(!c.estaAtiva());
    }

    @Test
    void consultaNaoPodeMudarDepoisDeFinalizada() {
        Consulta c = new Consulta(0, paciente, medico, LocalDateTime.now().plusDays(1));
        c.realizar();
        assertThrows(IllegalStateException.class, c::cancelar);
        assertThrows(IllegalStateException.class, c::realizar);
    }

    @Test
    void consultaExigePacienteMedicoEData() {
        LocalDateTime data = LocalDateTime.now().plusDays(1);
        assertThrows(IllegalArgumentException.class, () -> new Consulta(0, null, medico, data));
        assertThrows(IllegalArgumentException.class, () -> new Consulta(0, paciente, null, data));
        assertThrows(IllegalArgumentException.class, () -> new Consulta(0, paciente, medico, null));
    }

    @Test
    void relatorioEmSegundoPlanoContaPorStatusEUsaOutraThread() throws Exception {
        Consulta a = new Consulta(1, paciente, medico, LocalDateTime.now().plusDays(1));
        Consulta b = new Consulta(2, paciente, medico, LocalDateTime.now().plusDays(2), StatusConsulta.CANCELADA);
        try (RelatorioEmSegundoPlano rel = new RelatorioEmSegundoPlano()) {
            Future<ResumoConsultas> futuro = rel.gerar(List.of(a, b), 0);
            ResumoConsultas r = futuro.get();
            assertEquals(2, r.total());
            assertEquals(1L, r.porStatus().get(StatusConsulta.AGENDADA));
            assertEquals(1L, r.porStatus().get(StatusConsulta.CANCELADA));
            assertEquals(0L, r.porStatus().get(StatusConsulta.REALIZADA));
            assertEquals(2L, r.porMedico().get("Dra. Ana Exemplo"));
            assertNotEquals(Thread.currentThread().getName(), r.threadExecutora());
        }
    }
}
