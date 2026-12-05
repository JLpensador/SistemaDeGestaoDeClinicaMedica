package br.com.clinica.modelo;

import java.time.LocalDateTime;

/**
 * Agendamento que liga um {@link Paciente} a um {@link Medico}.
 * Cardinalidade: Paciente 1 — 0..* Consulta e Medico 1 — 0..* Consulta.
 */
public class Consulta {

    private final long id;
    private final Paciente paciente;
    private final Medico medico;
    private final LocalDateTime dataHora;
    private StatusConsulta status;

    /** Cria uma consulta nova, sempre no status AGENDADA. */
    public Consulta(long id, Paciente paciente, Medico medico, LocalDateTime dataHora) {
        this(id, paciente, medico, dataHora, StatusConsulta.AGENDADA);
    }

    /** Recria uma consulta já gravada (usado ao ler do banco). */
    public Consulta(long id, Paciente paciente, Medico medico,
                    LocalDateTime dataHora, StatusConsulta status) {
        if (paciente == null) {
            throw new IllegalArgumentException("Paciente obrigatório.");
        }
        if (medico == null) {
            throw new IllegalArgumentException("Médico obrigatório.");
        }
        if (dataHora == null) {
            throw new IllegalArgumentException("Data e horário obrigatórios.");
        }
        if (status == null) {
            throw new IllegalArgumentException("Status obrigatório.");
        }
        this.id = id;
        this.paciente = paciente;
        this.medico = medico;
        this.dataHora = dataHora;
        this.status = status;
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

    /** @return true se a consulta ainda ocupa o horário do médico */
    public boolean estaAtiva() {
        return status == StatusConsulta.AGENDADA;
    }

    /**
     * Marca a consulta como realizada.
     *
     * @throws IllegalStateException se ela não estiver AGENDADA
     */
    public void realizar() {
        if (status != StatusConsulta.AGENDADA) {
            throw new IllegalStateException("Somente consultas agendadas podem ser realizadas.");
        }
        status = StatusConsulta.REALIZADA;
    }

    /**
     * Cancela a consulta, liberando o horário do médico.
     *
     * @throws IllegalStateException se ela não estiver AGENDADA
     */
    public void cancelar() {
        if (status != StatusConsulta.AGENDADA) {
            throw new IllegalStateException("Somente consultas agendadas podem ser canceladas.");
        }
        status = StatusConsulta.CANCELADA;
    }

    @Override
    public String toString() {
        return "Consulta{id=" + id + ", paciente=" + paciente.getNome()
                + ", medico=" + medico.getNome() + ", dataHora=" + dataHora + ", status=" + status + "}";
    }
}
