
package br.com.clinica;

import java.time.LocalDateTime;


public class Consulta {

    private long id;
    private Paciente paciente;
    private Medico medico;
    private LocalDateTime dataHora;
    private StatusConsulta status;

    public enum StatusConsulta {
        AGENDADA,
        REALIZADA,
        CANCELADA
    }

    public Consulta(long id, Paciente paciente,
                    Medico medico, LocalDateTime dataHora) {

        if (paciente == null) {
            throw new IllegalArgumentException("Paciente obrigatório.");
        }

        if (medico == null) {
            throw new IllegalArgumentException("Médico obrigatório.");
        }

        if (dataHora == null) {
            throw new IllegalArgumentException("Data e horário obrigatórios.");
        }

        this.id = id;
        this.paciente = paciente;
        this.medico = medico;
        this.dataHora = dataHora;
        this.status = StatusConsulta.AGENDADA;
    }

    public long getId() {
        return id;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public Medico getMedico() {
        return medico;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public StatusConsulta getStatus() {
        return status;
    }

    public void realizar() {
        if (status != StatusConsulta.AGENDADA) {
            throw new IllegalStateException(
                "Somente consultas agendadas podem ser realizadas."
            );
        }
        status = StatusConsulta.REALIZADA;
    }

    public void cancelar() {
        if (status != StatusConsulta.AGENDADA) {
            throw new IllegalStateException(
                "Somente consultas agendadas podem ser canceladas."
            );
        }
        status = StatusConsulta.CANCELADA;
    }
}

