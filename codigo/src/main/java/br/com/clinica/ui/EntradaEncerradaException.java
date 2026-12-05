package br.com.clinica.ui;

/** Lançada quando a entrada do teclado acaba (Ctrl+D ou arquivo de entrada terminou). */
public class EntradaEncerradaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public EntradaEncerradaException() {
        super("Entrada encerrada.");
    }
}
