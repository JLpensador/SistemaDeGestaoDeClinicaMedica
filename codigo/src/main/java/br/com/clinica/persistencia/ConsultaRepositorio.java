package br.com.clinica.persistencia;

import br.com.clinica.modelo.Consulta;
import br.com.clinica.modelo.Medico;
import br.com.clinica.modelo.Paciente;
import br.com.clinica.modelo.StatusConsulta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Acesso ao banco para a tabela {@code consultas}. As leituras fazem JOIN com
 * pacientes e médicos para que o nome apareça na listagem.
 */
public class ConsultaRepositorio {

    // Todos os trechos de SQL abaixo são constantes: os valores digitados pelo usuário
    // entram somente por parâmetros (?), nunca por concatenação.
    private static final String SELECT_BASE = """
            SELECT c.id, c.data_hora, c.status,
                   p.id AS pac_id, p.nome AS pac_nome, p.data_nascimento, p.telefone,
                   m.id AS med_id, m.nome AS med_nome, m.especialidade, m.crm
              FROM consultas c
              JOIN pacientes p ON p.id = c.paciente_id
              JOIN medicos   m ON m.id = c.medico_id
            """;
    private static final String ORDEM = " ORDER BY c.data_hora, c.id";

    /**
     * Grava a consulta. Se o médico já tiver consulta AGENDADA no mesmo horário, o índice
     * único do banco rejeita com SQLException (código 1062). Paciente/médico inexistente
     * gera código 1452 (chave estrangeira).
     *
     * @return o id gerado
     */
    public long agendar(Consulta consulta) throws SQLException {
        String sql = "INSERT INTO consultas (paciente_id, medico_id, data_hora, status) VALUES (?, ?, ?, ?)";
        try (Connection c = ConexaoBanco.obterConexao();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, consulta.getPaciente().getId());
            ps.setLong(2, consulta.getMedico().getId());
            ps.setTimestamp(3, Timestamp.valueOf(consulta.getDataHora()));
            ps.setString(4, consulta.getStatus().name());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                chaves.next();
                return chaves.getLong(1);
            }
        }
    }

    /** @return todas as consultas, da mais antiga para a mais nova */
    public List<Consulta> listar() throws SQLException {
        return consultar(SELECT_BASE + ORDEM, null);
    }

    /** @return consultas de um paciente */
    public List<Consulta> listarPorPaciente(long pacienteId) throws SQLException {
        return consultar(SELECT_BASE + " WHERE c.paciente_id = ?" + ORDEM, pacienteId);
    }

    /** @return consultas de um médico */
    public List<Consulta> listarPorMedico(long medicoId) throws SQLException {
        return consultar(SELECT_BASE + " WHERE c.medico_id = ?" + ORDEM, medicoId);
    }

    /** @return consultas em determinado status */
    public List<Consulta> listarPorStatus(StatusConsulta status) throws SQLException {
        return consultar(SELECT_BASE + " WHERE c.status = ?" + ORDEM, status.name());
    }

    /** @return a consulta, ou vazio se o id não existir */
    public Optional<Consulta> buscarPorId(long id) throws SQLException {
        List<Consulta> lista = consultar(SELECT_BASE + " WHERE c.id = ?", id);
        return lista.isEmpty() ? Optional.empty() : Optional.of(lista.get(0));
    }

    /**
     * Troca o status somente se a consulta ainda estiver no status anterior esperado
     * (evita sobrescrever uma alteração feita por outra operação).
     *
     * @return true se a linha foi alterada
     */
    public boolean atualizarStatus(long id, StatusConsulta novo, StatusConsulta esperadoAnterior)
            throws SQLException {
        String sql = "UPDATE consultas SET status = ? WHERE id = ? AND status = ?";
        try (Connection c = ConexaoBanco.obterConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, novo.name());
            ps.setLong(2, id);
            ps.setString(3, esperadoAnterior.name());
            return ps.executeUpdate() > 0;
        }
    }

    /** @return true se uma consulta foi removida */
    public boolean excluir(long id) throws SQLException {
        try (Connection c = ConexaoBanco.obterConexao();
             PreparedStatement ps = c.prepareStatement("DELETE FROM consultas WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** @return true se o médico já tem consulta AGENDADA exatamente nesse horário */
    public boolean existeConsultaAtiva(long medicoId, LocalDateTime dataHora) throws SQLException {
        String sql = "SELECT 1 FROM consultas WHERE medico_id = ? AND data_hora = ? AND status = 'AGENDADA'";
        try (Connection c = ConexaoBanco.obterConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, medicoId);
            ps.setTimestamp(2, Timestamp.valueOf(dataHora));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private List<Consulta> consultar(String sql, Object parametro) throws SQLException {
        List<Consulta> lista = new ArrayList<>();
        try (Connection c = ConexaoBanco.obterConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (parametro instanceof Long l) {
                ps.setLong(1, l);
            } else if (parametro instanceof String s) {
                ps.setString(1, s);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    private Consulta mapear(ResultSet rs) throws SQLException {
        Paciente paciente = new Paciente(rs.getLong("pac_id"), rs.getString("pac_nome"),
                rs.getDate("data_nascimento").toLocalDate(), rs.getString("telefone"));
        Medico medico = new Medico(rs.getLong("med_id"), rs.getString("med_nome"),
                rs.getString("especialidade"), rs.getString("crm"));
        return new Consulta(rs.getLong("id"), paciente, medico,
                rs.getTimestamp("data_hora").toLocalDateTime(),
                StatusConsulta.valueOf(rs.getString("status")));
    }
}
