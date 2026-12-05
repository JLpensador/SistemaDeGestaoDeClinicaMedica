package br.com.clinica.ui;

import java.io.InputStream;
import java.io.PrintStream;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.Function;

/**
 * Leitura validada do teclado. Todo método repete a pergunta até receber um valor
 * válido, então o programa nunca encerra por causa de uma entrada errada.
 */
public class Console {

    public static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    public static final DateTimeFormatter FORMATO_DATA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);

    private final Scanner entrada;
    private final PrintStream saida;

    public Console(InputStream entrada, PrintStream saida) {
        this.entrada = new Scanner(entrada, java.nio.charset.StandardCharsets.UTF_8);
        this.saida = saida;
    }

    public void mensagem(String texto) {
        saida.println(texto);
    }

    public void erro(String texto) {
        saida.println("  [!] " + texto);
    }

    public PrintStream saida() {
        return saida;
    }

    /** Mostra o texto e devolve a linha digitada. */
    public String lerLinha(String pergunta) {
        saida.print(pergunta);
        if (!entrada.hasNextLine()) {
            throw new EntradaEncerradaException();
        }
        return entrada.nextLine();
    }

    /** Lê um número inteiro entre min e max (inclusive). */
    public int lerOpcao(String pergunta, int min, int max) {
        while (true) {
            String texto = lerLinha(pergunta).trim();
            try {
                int valor = Integer.parseInt(texto);
                if (valor >= min && valor <= max) {
                    return valor;
                }
            } catch (NumberFormatException e) {
                // cai na mensagem abaixo
            }
            erro("Opção inválida. Digite um número de " + min + " a " + max + ".");
        }
    }

    /** Lê um identificador numérico positivo. */
    public long lerId(String pergunta) {
        while (true) {
            String texto = lerLinha(pergunta).trim();
            try {
                long valor = Long.parseLong(texto);
                if (valor > 0) {
                    return valor;
                }
            } catch (NumberFormatException e) {
                // cai na mensagem abaixo
            }
            erro("Identificador inválido. Digite um número inteiro positivo.");
        }
    }

    /**
     * Lê um texto e converte/valida com a função dada. Se ela lançar
     * {@link IllegalArgumentException}, mostra a mensagem e pergunta de novo.
     */
    public <T> T ler(String pergunta, Function<String, T> conversor) {
        while (true) {
            String texto = lerLinha(pergunta);
            try {
                return conversor.apply(texto);
            } catch (IllegalArgumentException e) {
                erro(e.getMessage());
            }
        }
    }

    /** Igual a {@link #ler}, mas Enter em branco significa "manter o valor atual". */
    public <T> Optional<T> lerOpcional(String pergunta, Function<String, T> conversor) {
        while (true) {
            String texto = lerLinha(pergunta);
            if (texto.isBlank()) {
                return Optional.empty();
            }
            try {
                return Optional.of(conversor.apply(texto));
            } catch (IllegalArgumentException e) {
                erro(e.getMessage());
            }
        }
    }

    /** Pergunta sim/não. */
    public boolean confirmar(String pergunta) {
        while (true) {
            String texto = lerLinha(pergunta + " (s/n): ").trim().toLowerCase();
            if (texto.equals("s") || texto.equals("sim")) {
                return true;
            }
            if (texto.equals("n") || texto.equals("nao") || texto.equals("não")) {
                return false;
            }
            erro("Responda com 's' ou 'n'.");
        }
    }

    /** Converte "dd/MM/aaaa". */
    public static LocalDate converterData(String texto) {
        try {
            return LocalDate.parse(texto.trim(), FORMATO_DATA);
        } catch (DateTimeException e) {
            throw new IllegalArgumentException("Data inválida. Use o formato dd/MM/aaaa (ex.: 25/12/2026).");
        }
    }

    /** Converte "dd/MM/aaaa HH:mm". */
    public static LocalDateTime converterDataHora(String texto) {
        try {
            return LocalDateTime.parse(texto.trim().replaceAll("\\s+", " "), FORMATO_DATA_HORA);
        } catch (DateTimeException e) {
            throw new IllegalArgumentException(
                    "Data/hora inválida. Use o formato dd/MM/aaaa HH:mm (ex.: 25/12/2026 14:30).");
        }
    }
}
