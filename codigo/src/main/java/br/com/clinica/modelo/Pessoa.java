package br.com.clinica.modelo;

/**
 * Abstração das informações em comum entre {@link Paciente} e {@link Medico}:
 * identificador e nome. A generalização se justifica porque as duas classes
 * compartilham atributos <b>e</b> a mesma regra de validação do nome.
 */
public abstract class Pessoa {

    /** Tamanho máximo do nome (igual ao VARCHAR(120) do banco). */
    public static final int TAMANHO_MAXIMO_NOME = 120;

    private final long id;
    private String nome;

    /**
     * @param id   identificador (0 quando o objeto ainda não foi gravado)
     * @param nome nome completo; não pode ser vazio
     * @throws IllegalArgumentException se o nome for inválido
     */
    protected Pessoa(long id, String nome) {
        this.id = id;
        this.nome = validarNome(nome);
    }

    public long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    /**
     * Altera o nome aplicando a mesma validação do construtor.
     *
     * @throws IllegalArgumentException se o nome for inválido
     */
    public void setNome(String nome) {
        this.nome = validarNome(nome);
    }

    /**
     * Valida e normaliza (remove espaços das pontas) um nome.
     *
     * @return o nome sem espaços nas extremidades
     * @throws IllegalArgumentException se for nulo, vazio ou maior que o limite
     */
    public static String validarNome(String nome) {
        return exigirTexto(nome, "O nome", TAMANHO_MAXIMO_NOME);
    }

    /**
     * Valida um texto obrigatório com tamanho máximo.
     *
     * @param valor  texto digitado
     * @param rotulo nome do campo com artigo, ex.: "O telefone"
     * @param maximo quantidade máxima de caracteres
     * @return texto sem espaços nas extremidades
     */
    protected static String exigirTexto(String valor, String rotulo, int maximo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(rotulo + " é obrigatório.");
        }
        String limpo = valor.trim();
        if (limpo.length() > maximo) {
            throw new IllegalArgumentException(rotulo + " deve ter no máximo " + maximo + " caracteres.");
        }
        return limpo;
    }
}
