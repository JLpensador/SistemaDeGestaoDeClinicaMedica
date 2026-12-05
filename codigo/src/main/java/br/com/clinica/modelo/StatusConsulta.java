package br.com.clinica.modelo;

/** Situação de uma consulta. Somente AGENDADA ocupa o horário do médico. */
public enum StatusConsulta {
    AGENDADA,
    REALIZADA,
    CANCELADA
}
