package br.com.clinica.modelo;

import java.util.Locale;

/** Médico da clínica. Possui 0..* {@link Consulta}. O CRM é único no banco. */
public class Medico extends Pessoa {

    private String especialidade;
    private String crm;

    /**
     * @param id            identificador (0 se ainda não gravado)
     * @param nome          nome do médico
     * @param especialidade especialidade (até 80 caracteres)
     * @param crm           CRM fictício (até 30 caracteres, gravado em maiúsculas)
     * @throws IllegalArgumentException se algum campo for inválido
     */
    public Medico(long id, String nome, String especialidade, String crm) {
        super(id, nome);
        this.especialidade = validarEspecialidade(especialidade);
        this.crm = validarCrm(crm);
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public String getCrm() {
        return crm;
    }

    /** Atualiza a especialidade aplicando a validação. */
    public void atualizarEspecialidade(String novaEspecialidade) {
        this.especialidade = validarEspecialidade(novaEspecialidade);
    }

    /** Atualiza o CRM aplicando a validação (a unicidade é garantida pelo banco). */
    public void atualizarCrm(String novoCrm) {
        this.crm = validarCrm(novoCrm);
    }

    /** @return especialidade sem espaços nas pontas */
    public static String validarEspecialidade(String especialidade) {
        return exigirTexto(especialidade, "A especialidade", 80);
    }

    /**
     * Normaliza o CRM para maiúsculas para que "crm-1" e "CRM-1" sejam o mesmo valor.
     *
     * @return CRM normalizado
     */
    public static String validarCrm(String crm) {
        String limpo = exigirTexto(crm, "O CRM", 30).toUpperCase(Locale.ROOT);
        if (!limpo.matches("[A-Z0-9/\\- ]+")) {
            throw new IllegalArgumentException("CRM inválido. Use apenas letras, números, '/' e '-'.");
        }
        return limpo;
    }

    @Override
    public String toString() {
        return "Medico{id=" + getId() + ", nome='" + getNome() + "', crm='" + crm + "'}";
    }
}
