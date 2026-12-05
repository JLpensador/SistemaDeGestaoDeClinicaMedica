package br.com.clinica.servico;

/**
 * Erro de regra de negócio ou de banco, já com mensagem pronta para o usuário.
 * É checada de propósito: obriga a camada de interface a tratar e mostrar o problema.
 */
public class ClinicaException extends Exception {

    private static final long serialVersionUID = 1L;

    public ClinicaException(String mensagem) {
        super(mensagem);
    }

    public ClinicaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
