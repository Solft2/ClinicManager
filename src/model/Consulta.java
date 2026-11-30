package model;
import enums.StatusConsultas;
import java.util.UUID;
import java.time.LocalDate;
import exceptions.StatusInvalidoException;


public class Consulta {

    private final String id;
    private final Paciente paciente;
    private final ProfissionalSaude profissional;
    private final HoraAtendimento horario;
    private final TipoAtendimento tipo;
    private StatusConsultas status;

    public Consulta(
        Paciente paciente,
        ProfissionalSaude profissional,
        HoraAtendimento horario,
        TipoAtendimento tipo) {

        this(
            UUID.randomUUID().toString(),
            paciente,
            profissional,
            horario,
            tipo,
            StatusConsultas.AGENDADA
        );
    }

    public Consulta(
            String id,
            Paciente paciente,
            ProfissionalSaude profissional,
            HoraAtendimento horario,
            TipoAtendimento tipo,
            StatusConsultas status) {

        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "O identificador da consulta não pode ser vazio."
            );
        }

        if (paciente == null) {
            throw new IllegalArgumentException(
                "A consulta precisa ter um paciente."
            );
        }

        if (profissional == null) {
            throw new IllegalArgumentException(
                "A consulta precisa ter um profissional responsável."
            );
        }

        if (horario == null) {
            throw new IllegalArgumentException(
                "A consulta precisa ter um horário reservado."
            );
        }

        if (tipo == null) {
            throw new IllegalArgumentException(
                "A consulta precisa ter um tipo de atendimento."
            );
        }

        if (status == null) {
            throw new IllegalArgumentException(
                "O status da consulta não pode ser nulo."
            );
        }

        this.id = id;
        this.paciente = paciente;
        this.profissional = profissional;
        this.horario = horario;
        this.tipo = tipo;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public ProfissionalSaude getProfissional() {
        return profissional;
    }

    public HoraAtendimento getHorario() {
        return horario;
    }

    public TipoAtendimento getTipo() {
        return tipo;
    }

    public StatusConsultas getStatus() {
        return status;
    }

    public boolean realizar() {

        if (status != StatusConsultas.AGENDADA) {
            return false;}

        if (horario.getData().isAfter(LocalDate.now())) {
            throw new StatusInvalidoException("Não é possível marcar a consulta como realizada antes da data agendada, marque após acontecer");}

        long duracao = horario.calcularDuracao();

        if (!profissional.validarAtendimento(duracao)) {
            return false;}

        status = StatusConsultas.REALIZADA;

        return true;}
    
public boolean cancelar() {

    if (status != StatusConsultas.AGENDADA) {
        return false;
    }

    status = StatusConsultas.CANCELADA;
    return true;
}

public boolean restaurarAgendada() {

    if (status != StatusConsultas.CANCELADA) {
        return false;
    }

    status = StatusConsultas.AGENDADA;
    return true;
}
}
