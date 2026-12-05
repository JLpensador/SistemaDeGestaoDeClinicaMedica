package br.com.clinica.persistencia;

import br.com.clinica.modelo.Medico;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Acesso ao banco para a tabela {@code medicos} (CRUD com SQL parametrizado). */
public class MedicoRepositorio {

    /**
     * Grava um novo médico. CRM repetido faz o banco lançar SQLException (código 1062).
     *
     * @return o id gerado
     */
    public long inserir(Medico m) throws SQLException {
        String sql = "INSERT INTO medicos (nome, especialidade, crm) VALUES (?, ?, ?)";
        try (Connection c = ConexaoBanco.obterConexao();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getNome());
            ps.setString(2, m.getEspecialidade());
            ps.setString(3, m.getCrm());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                chaves.next();
                return chaves.getLong(1);
            }
        }
    }

    /** @return todos os médicos em ordem alfabética */
    public List<Medico> listar() throws SQLException {
        String sql = "SELECT id, nome, especialidade, crm FROM medicos ORDER BY nome, id";
        List<Medico> lista = new ArrayList<>();
        try (Connection c = ConexaoBanco.obterConexao();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    /** @return o médico, ou vazio se o id não existir */
    public Optional<Medico> buscarPorId(long id) throws SQLException {
        String sql = "SELECT id, nome, especialidade, crm FROM medicos WHERE id = ?";
        try (Connection c = ConexaoBanco.obterConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    /** @return true se alguma linha foi alterada */
    public boolean atualizar(Medico m) throws SQLException {
        String sql = "UPDATE medicos SET nome = ?, especialidade = ?, crm = ? WHERE id = ?";
        try (Connection c = ConexaoBanco.obterConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getNome());
            ps.setString(2, m.getEspecialidade());
            ps.setString(3, m.getCrm());
            ps.setLong(4, m.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /** @return true se alguma linha foi removida (código 1451 se houver consultas vinculadas) */
    public boolean excluir(long id) throws SQLException {
        try (Connection c = ConexaoBanco.obterConexao();
             PreparedStatement ps = c.prepareStatement("DELETE FROM medicos WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Medico mapear(ResultSet rs) throws SQLException {
        return new Medico(rs.getLong("id"), rs.getString("nome"),
                rs.getString("especialidade"), rs.getString("crm"));
    }
}
