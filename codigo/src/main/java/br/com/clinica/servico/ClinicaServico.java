package br.com.clinica.servico;

import br.com.clinica.modelo.Consulta;
import br.com.clinica.modelo.Medico;
import br.com.clinica.modelo.Paciente;
import br.com.clinica.modelo.StatusConsulta;
import br.com.clinica.persistencia.ConsultaRepositorio;
import br.com.clinica.persistencia.MedicoRepositorio;
import br.com.clinica.persistencia.PacienteRepositorio;

import java.sql.SQLException;
import java.sql.SQLNonTransientConnectionException;
import java.sql.SQLTransientConnectionException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Regras do sistema. A interface (menu) fala somente com esta classe, e esta classe
 * usa os repositórios. Aqui as {@link SQLException} viram {@link ClinicaException}
 * com mensagens claras.
 *
 * <p><b>Regra da agenda (dupla proteção):</b> {@link #validarAgenda} faz uma verificação
 * prévia para dar uma mensagem amigável, e o índice único
 * {@code UNIQUE (medico_id, horario_ativo)} do banco é a garantia final: mesmo que dois
 * agendamentos simultâneos passem pela verificação, o banco recusa o segundo (código 1062).
 */
public class ClinicaServico {

    private static final int ERRO_DUPLICADO = 1062;
    private static final int ERRO_FK_PAI_REFERENCIADO = 1451;
    private static final int ERRO_FK_PAI_INEXISTENTE = 1452;
    private static final int ERRO_BANCO_DESCONHECIDO = 1049;

    private final PacienteRepositorio pacientes;
    private final MedicoRepositorio medicos;
    private final ConsultaRepositorio consultas;

    public ClinicaServico() {
        this(new PacienteRepositorio(), new MedicoRepositorio(), new ConsultaRepositorio());
    }

    public ClinicaServico(PacienteRepositorio pacientes, MedicoRepositorio medicos,
                          ConsultaRepositorio consultas) {
        this.pacientes = pacientes;
        this.medicos = medicos;
        this.consultas = consultas;
    }

    // ------------------------------------------------------------------ pacientes

    /** @return o id do paciente gravado */
    public long cadastrarPaciente(String nome, LocalDate nascimento, String telefone)
            throws ClinicaException {
        Paciente p = new Paciente(0, nome, nascimento, telefone);
        try {
            return pacientes.inserir(p);
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    public List<Paciente> listarPacientes() throws ClinicaException {
        try {
            return pacientes.listar();
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    public Paciente buscarPaciente(long id) throws ClinicaException {
        try {
            return pacientes.buscarPorId(id)
                    .orElseThrow(() -> new ClinicaException("Paciente " + id + " não encontrado."));
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    /** Atualiza nome, nascimento e telefone (validações do modelo se aplicam). */
    public void atualizarPaciente(long id, String nome, LocalDate nascimento, String telefone)
            throws ClinicaException {
        Paciente p = buscarPaciente(id);
        p.setNome(nome);
        p.atualizarDataNascimento(nascimento);
        p.atualizarTelefone(telefone);
        try {
            pacientes.atualizar(p);
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    /**
     * Regra documentada (T10): paciente com consultas vinculadas <b>não</b> pode ser
     * excluído; a chave estrangeira com ON DELETE RESTRICT recusa a operação.
     */
    public void excluirPaciente(long id) throws ClinicaException {
        try {
            if (!pacientes.excluir(id)) {
                throw new ClinicaException("Paciente " + id + " não encontrado.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == ERRO_FK_PAI_REFERENCIADO) {
                throw new ClinicaException("Exclusão recusada: o paciente possui consultas vinculadas. "
                        + "Exclua as consultas antes.", e);
            }
            throw traduzir(e);
        }
    }

    // -------------------------------------------------------------------- médicos

    /** @return o id do médico gravado */
    public long cadastrarMedico(String nome, String especialidade, String crm) throws ClinicaException {
        Medico m = new Medico(0, nome, especialidade, crm);
        try {
            return medicos.inserir(m);
        } catch (SQLException e) {
            if (e.getErrorCode() == ERRO_DUPLICADO) {
                throw new ClinicaException("Já existe um médico com o CRM " + m.getCrm() + ".", e);
            }
            throw traduzir(e);
        }
    }

    public List<Medico> listarMedicos() throws ClinicaException {
        try {
            return medicos.listar();
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    public Medico buscarMedico(long id) throws ClinicaException {
        try {
            return medicos.buscarPorId(id)
                    .orElseThrow(() -> new ClinicaException("Médico " + id + " não encontrado."));
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    /** Atualiza nome, especialidade e CRM (o CRM continua único). */
    public void atualizarMedico(long id, String nome, String especialidade, String crm)
            throws ClinicaException {
        Medico m = buscarMedico(id);
        m.setNome(nome);
        m.atualizarEspecialidade(especialidade);
        m.atualizarCrm(crm);
        try {
            medicos.atualizar(m);
        } catch (SQLException e) {
            if (e.getErrorCode() == ERRO_DUPLICADO) {
                throw new ClinicaException("Já existe outro médico com o CRM " + m.getCrm() + ".", e);
            }
            throw traduzir(e);
        }
    }

    /** Médico com consultas vinculadas não pode ser excluído (mesma regra do paciente). */
    public void excluirMedico(long id) throws ClinicaException {
        try {
            if (!medicos.excluir(id)) {
                throw new ClinicaException("Médico " + id + " não encontrado.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == ERRO_FK_PAI_REFERENCIADO) {
                throw new ClinicaException("Exclusão recusada: o médico possui consultas vinculadas. "
                        + "Exclua as consultas antes.", e);
            }
            throw traduzir(e);
        }
    }

    // ------------------------------------------------------------------- consultas

    /**
     * Agenda uma consulta para paciente e médico existentes, em data futura e sem
     * conflito de horário para o médico.
     *
     * @return o id da consulta criada
     */
    public long agendarConsulta(long pacienteId, long medicoId, LocalDateTime dataHora)
            throws ClinicaException {
        if (dataHora == null || !dataHora.isAfter(LocalDateTime.now())) {
            throw new ClinicaException("A consulta deve ser marcada para uma data e hora futuras.");
        }
        Paciente paciente = buscarPaciente(pacienteId);
        Medico medico = buscarMedico(medicoId);
        validarAgenda(medicoId, dataHora);
        try {
            return consultas.agendar(new Consulta(0, paciente, medico, dataHora));
        } catch (SQLException e) {
            if (e.getErrorCode() == ERRO_DUPLICADO) {
                throw new ClinicaException(mensagemConflito(medico, dataHora), e);
            }
            if (e.getErrorCode() == ERRO_FK_PAI_INEXISTENTE) {
                throw new ClinicaException("Paciente ou médico inexistente.", e);
            }
            throw traduzir(e);
        }
    }

    /**
     * Verificação prévia da agenda (mensagem amigável). A garantia definitiva é o
     * índice único do banco.
     *
     * @throws ClinicaException se o médico já tem consulta AGENDADA nesse horário
     */
    public void validarAgenda(long medicoId, LocalDateTime dataHora) throws ClinicaException {
        try {
            if (consultas.existeConsultaAtiva(medicoId, dataHora)) {
                throw new ClinicaException(mensagemConflito(buscarMedico(medicoId), dataHora));
            }
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    public List<Consulta> listarConsultas() throws ClinicaException {
        try {
            return consultas.listar();
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    public List<Consulta> listarConsultasPorPaciente(long pacienteId) throws ClinicaException {
        buscarPaciente(pacienteId);
        try {
            return consultas.listarPorPaciente(pacienteId);
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    public List<Consulta> listarConsultasPorMedico(long medicoId) throws ClinicaException {
        buscarMedico(medicoId);
        try {
            return consultas.listarPorMedico(medicoId);
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    public List<Consulta> listarConsultasPorStatus(StatusConsulta status) throws ClinicaException {
        try {
            return consultas.listarPorStatus(status);
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    /** AGENDADA → REALIZADA. */
    public void realizarConsulta(long id) throws ClinicaException {
        mudarStatus(id, StatusConsulta.REALIZADA);
    }

    /** AGENDADA → CANCELADA (o horário do médico fica livre de novo). */
    public void cancelarConsulta(long id) throws ClinicaException {
        mudarStatus(id, StatusConsulta.CANCELADA);
    }

    /** Remove a consulta definitivamente (para correção de cadastro). */
    public void excluirConsulta(long id) throws ClinicaException {
        try {
            if (!consultas.excluir(id)) {
                throw new ClinicaException("Consulta " + id + " não encontrada.");
            }
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    private void mudarStatus(long id, StatusConsulta novo) throws ClinicaException {
        try {
            Consulta consulta = consultas.buscarPorId(id)
                    .orElseThrow(() -> new ClinicaException("Consulta " + id + " não encontrada."));
            StatusConsulta anterior = consulta.getStatus();
            try {
                if (novo == StatusConsulta.REALIZADA) {
                    consulta.realizar();
                } else {
                    consulta.cancelar();
                }
            } catch (IllegalStateException e) {
                throw new ClinicaException(e.getMessage() + " Status atual: " + anterior + ".", e);
            }
            if (!consultas.atualizarStatus(id, novo, anterior)) {
                throw new ClinicaException("A consulta foi alterada por outra operação. Tente novamente.");
            }
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    // --------------------------------------------------------------------- apoio

    private String mensagemConflito(Medico medico, LocalDateTime dataHora) {
        return "Conflito de agenda: " + medico.getNome() + " já tem consulta agendada em "
                + String.format("%02d/%02d/%d às %02d:%02d", dataHora.getDayOfMonth(),
                dataHora.getMonthValue(), dataHora.getYear(), dataHora.getHour(), dataHora.getMinute())
                + ".";
    }

    /** Converte erros genéricos do banco em mensagens que o usuário entende. */
    private ClinicaException traduzir(SQLException e) {
        String estado = e.getSQLState();
        if (e instanceof SQLTransientConnectionException || e instanceof SQLNonTransientConnectionException
                || (estado != null && estado.startsWith("08"))) {
            return new ClinicaException("Banco de dados indisponível. Verifique se o MySQL está em "
                    + "execução e se DB_URL/DB_USER/DB_PASS estão corretos.", e);
        }
        if (estado != null && estado.startsWith("28")) {
            return new ClinicaException("Usuário ou senha do banco inválidos (confira DB_USER e DB_PASS).", e);
        }
        if (e.getErrorCode() == ERRO_BANCO_DESCONHECIDO) {
            return new ClinicaException("Banco 'clinica_np2' não encontrado. Execute o script banco/clinica_np2.sql.", e);
        }
        return new ClinicaException("Erro no banco de dados: " + e.getMessage(), e);
    }
}
