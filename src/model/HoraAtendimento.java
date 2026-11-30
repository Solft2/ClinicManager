package model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Duration;

public class HoraAtendimento {

    private LocalDate data;
    private LocalTime horaInicio;
    private LocalTime horaFim;
    private boolean disponivel;

    public HoraAtendimento(LocalDate data, LocalTime horaInicio, LocalTime horaFim) {

        if (data == null) {
            throw new IllegalArgumentException(
                "A data do atendimento não pode ser nula."
            );
        }

        if(data.isBefore(LocalDate.now())){
            throw new IllegalArgumentException(
                "A data do atendimento não pode ser anterior à data atual."
            );
        }

        if (horaInicio == null || horaFim == null) {
            throw new IllegalArgumentException(
                "Os horários não podem ser nulos."
            );
        }

        if(data.equals(LocalDate.now()) && !horaInicio.isAfter(LocalTime.now())){
            throw new IllegalArgumentException(
                "O horário de início do atendimento não pode ser anterior ao horário atual."
            );
        }

        if (!horaInicio.isBefore(horaFim)) {
            throw new IllegalArgumentException(
                "O horário de início deve ser anterior ao horário de fim."
            );
        }

        this.data = data;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
        this.disponivel = true;
    }

    public LocalDate getData() {
        return data;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public LocalTime getHoraFim() {
        return horaFim;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public long calcularDuracao() {
    return Duration.between(horaInicio, horaFim).toMinutes();
    }

    public boolean verificarConflito(HoraAtendimento outro) {

        if (outro == null) {
            throw new IllegalArgumentException(
                "O horário informado não pode ser nulo."
            );
        }

        if (!this.data.equals(outro.getData())) {
            return false;
        }

        return this.horaInicio.isBefore(outro.getHoraFim()) &&
               this.horaFim.isAfter(outro.getHoraInicio());
    }

    public boolean ocuparHorario() {

        if (!disponivel) {
            return false;
        }

        this.disponivel = false;
        return true;
    }

    public boolean liberarHorario() {

        if (disponivel) {
            return false;
        }

        this.disponivel = true;
        return true;
    }
}