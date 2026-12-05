package br.com.clinica.relatorio;

import br.com.clinica.modelo.Consulta;
import br.com.clinica.modelo.StatusConsulta;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Demonstração de concorrência: o resumo das consultas é calculado numa thread própria
 * ({@link ExecutorService}) enquanto a thread principal continua livre.
 *
 * <p><b>Cuidados com estado compartilhado:</b>
 * <ul>
 *   <li>a thread de fundo recebe uma <i>cópia imutável</i> da lista ({@link List#copyOf}),
 *       então não enxerga alterações feitas depois pela thread principal;</li>
 *   <li>os mapas de contagem são variáveis locais da tarefa — nenhuma outra thread os toca;</li>
 *   <li>o resultado é um {@code record} com mapas somente-leitura, e a transferência é feita por
 *       {@link Future#get()}, que garante visibilidade (happens-before);</li>
 *   <li>não há acesso concorrente ao banco: a leitura é feita antes, na thread principal.</li>
 * </ul>
 */
public class RelatorioEmSegundoPlano implements AutoCloseable {

    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "relatorio-fundo");
        t.setDaemon(true);
        return t;
    });

    /**
     * Inicia o cálculo em segundo plano.
     *
     * @param consultas consultas já lidas do banco
     * @param atrasoMs  atraso artificial (ms) para tornar a execução paralela visível na demonstração
     * @return {@link Future} com o resumo
     */
    public Future<ResumoConsultas> gerar(List<Consulta> consultas, long atrasoMs) {
        List<Consulta> copia = List.copyOf(consultas);
        return executor.submit(() -> {
            if (atrasoMs > 0) {
                Thread.sleep(atrasoMs);
            }
            return resumir(copia, Thread.currentThread().getName());
        });
    }

    /** Cálculo puro (sem estado compartilhado); público para facilitar o teste. */
    public static ResumoConsultas resumir(List<Consulta> consultas, String nomeThread) {
        Map<StatusConsulta, Long> porStatus = new EnumMap<>(StatusConsulta.class);
        for (StatusConsulta s : StatusConsulta.values()) {
            porStatus.put(s, 0L);
        }
        Map<String, Long> porMedico = new TreeMap<>();
        for (Consulta c : consultas) {
            porStatus.merge(c.getStatus(), 1L, Long::sum);
            porMedico.merge(c.getMedico().getNome(), 1L, Long::sum);
        }
        return new ResumoConsultas(consultas.size(), Collections.unmodifiableMap(porStatus),
                Collections.unmodifiableMap(porMedico), nomeThread);
    }

    @Override
    public void close() {
        executor.shutdown();
    }
}
