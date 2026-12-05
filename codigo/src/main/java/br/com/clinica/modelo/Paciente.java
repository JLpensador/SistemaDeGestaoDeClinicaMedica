package br.com.clinica.modelo;

import java.time.LocalDate;

/** Paciente da clínica. Possui 0..* {@link Consulta}. */
public class Paciente extends Pessoa {

    private LocalDate dataNascimento;
    private String telefone;

    /**
     * @param id             identificador (0 se ainda não gravado)
     * @param nome           nome completo
     * @param dataNascimento data de nascimento (não pode ser futura)
     * @param telefone       telefone com pelo menos 8 dígitos
     * @throws IllegalArgumentException se algum campo for inválido
     */
    public Paciente(long id, String nome, LocalDate dataNascimento, String telefone) {
        super(id, nome);
        this.dataNascimento = validarDataNascimento(dataNascimento);
        this.telefone = validarTelefone(telefone);
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public String getTelefone() {
        return telefone;
    }

    /** Atualiza o telefone aplicando a validação. */
    public void atualizarTelefone(String novoTelefone) {
        this.telefone = validarTelefone(novoTelefone);
    }

    /** Atualiza a data de nascimento aplicando a validação. */
    public void atualizarDataNascimento(LocalDate novaData) {
        this.dataNascimento = validarDataNascimento(novaData);
    }

    /**
     * @return a própria data, se válida
     * @throws IllegalArgumentException se nula, futura ou anterior a 1900
     */
    public static LocalDate validarDataNascimento(LocalDate data) {
        if (data == null) {
            throw new IllegalArgumentException("A data de nascimento é obrigatória.");
        }
        if (data.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("A data de nascimento não pode estar no futuro.");
        }
        if (data.isBefore(LocalDate.of(1900, 1, 1))) {
            throw new IllegalArgumentException("A data de nascimento é anterior a 1900.");
        }
        return data;
    }

    /**
     * Aceita números, espaços, parênteses, "+" e "-", com pelo menos 8 dígitos.
     *
     * @return telefone sem espaços nas pontas
     */
    public static String validarTelefone(String telefone) {
        String limpo = exigirTexto(telefone, "O telefone", 25);
        if (!limpo.matches("[0-9()+\\- ]+") || limpo.replaceAll("\\D", "").length() < 8) {
            throw new IllegalArgumentException(
                    "Telefone inválido. Use números, espaços, ( ) + - e pelo menos 8 dígitos.");
        }
        return limpo;
    }

    @Override
    public String toString() {
        return "Paciente{id=" + getId() + ", nome='" + getNome() + "'}";
    }
}
