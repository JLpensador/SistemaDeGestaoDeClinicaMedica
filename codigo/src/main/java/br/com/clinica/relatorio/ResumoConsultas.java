package br.com.clinica.relatorio;

import br.com.clinica.modelo.StatusConsulta;

import java.util.Map;

/**
 * Resultado imutável do relatório em segundo plano.
 *
 * @param total            quantidade total de consultas analisadas
 * @param porStatus        contagem por status
 * @param porMedico        contagem por nome de médico
 * @param threadExecutora  nome da thread que gerou o relatório
 */
public record ResumoConsultas(int total, Map<StatusConsulta, Long> porStatus,
                              Map<String, Long> porMedico, String threadExecutora) {
}
