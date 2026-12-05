package br.com.clinica.persistencia;

import br.com.clinica.modelo.Paciente;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Acesso ao banco para a tabela {@code pacientes} (CRUD com SQL parametrizado). */
public class PacienteRepositorio {

    /**
     * Grava um novo paciente.
     *
     * @return o id gerado pelo banco
     */
    public long inserir(Paciente p) throws SQLException {
        String sql = "INSERT INTO pacientes (nome, data_nascimento, telefone) VALUES (?, ?, ?)";
        try (Connection c = ConexaoBanco.obterConexao();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNome());
            ps.setDate(2, Date.valueOf(p.getDataNascimento()));
            ps.setString(3, p.getTelefone());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                chaves.next();
                return chaves.getLong(1);
            }
        }
    }

    /** @return todos os pacientes em ordem alfabética (coleção em memória, cópia do banco) */
    public List<Paciente> listar() throws SQLException {
        String sql = "SELECT id, nome, data_nascimento, telefone FROM pacientes ORDER BY nome, id";
        List<Paciente> lista = new ArrayList<>();
        try (Connection c = ConexaoBanco.obterConexao();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    /** @return o paciente, ou vazio se o id não existir */
    public Optional<Paciente> buscarPorId(long id) throws SQLException {
        String sql = "SELECT id, nome, data_nascimento, telefone FROM pacientes WHERE id = ?";
        try (Connection c = ConexaoBanco.obterConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    /** @return true se alguma linha foi alterada */
    public boolean atualizar(Paciente p) throws SQLException {
        String sql = "UPDATE pacientes SET nome = ?, data_nascimento = ?, telefone = ? WHERE id = ?";
        try (Connection c = ConexaoBanco.obterConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNome());
            ps.setDate(2, Date.valueOf(p.getDataNascimento()));
            ps.setString(3, p.getTelefone());
            ps.setLong(4, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Exclui o paciente. Se houver consultas vinculadas, a chave estrangeira
     * (ON DELETE RESTRICT) faz o banco lançar SQLException com código 1451.
     *
     * @return true se alguma linha foi removida
     */
    public boolean excluir(long id) throws SQLException {
        try (Connection c = ConexaoBanco.obterConexao();
             PreparedStatement ps = c.prepareStatement("DELETE FROM pacientes WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Paciente mapear(ResultSet rs) throws SQLException {
        return new Paciente(rs.getLong("id"), rs.getString("nome"),
                rs.getDate("data_nascimento").toLocalDate(), rs.getString("telefone"));
    }
}
