
package model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class Agenda {

    private ProfissionalSaude responsavel;
    private List<HoraAtendimento> hora;

    public Agenda(ProfissionalSaude responsavel) {

        if (responsavel == null) {
            throw new IllegalArgumentException(
                "A agenda precisa ter um profissional responsável."
            );
        }

        this.responsavel = responsavel;
        this.hora = new ArrayList<>();
    }


    public List<HoraAtendimento> getHora() {
        return new ArrayList<>(hora);
    }

    public ProfissionalSaude getResponsavel() {
        return responsavel;
    }

    public boolean adicionarHorario(HoraAtendimento novoHorario) {

        if (novoHorario == null) {
            throw new IllegalArgumentException(
                "O horário informado não pode ser nulo."
            );
        }

        for (HoraAtendimento h : hora) {

            if (h.verificarConflito(novoHorario)) {
                return false;
            }
        }

        hora.add(novoHorario);
        return true;
    }

    public boolean verificarDisponibilidade(
        LocalDate data, LocalTime inicio, LocalTime fim) {

        if (!responsavel.getStatus()) {
            return false;
        }

        if (data == null || inicio == null || fim == null ||
            !inicio.isBefore(fim)) {
            return false;
        }

        for (HoraAtendimento h : hora) {

            if (h.getData().equals(data) &&
                h.isDisponivel() &&
                h.getHoraInicio().equals(inicio) &&
                h.getHoraFim().equals(fim)) {

                return true;
            }
        }

        return false;
    }

    public List<HoraAtendimento> listarHorariosDisponiveis() {

        List<HoraAtendimento> disponiveis = new ArrayList<>();

        if (!responsavel.getStatus()) {
            return disponiveis;
        }

        for (HoraAtendimento h : hora) {

            if (h.isDisponivel()) {
                disponiveis.add(h);
            }
        }

        return disponiveis;
    }


    public boolean ocuparHorario(
        LocalDate data, LocalTime inicio, LocalTime fim) {

        if (!verificarDisponibilidade(data, inicio, fim)) {
            return false;
        }

        for (HoraAtendimento h : hora) {

            if (h.getData().equals(data) &&
                h.getHoraInicio().equals(inicio) &&
                h.getHoraFim().equals(fim)) {

                return h.ocuparHorario();
            }
        }

        return false;
    }


    public boolean liberarHorario(
        LocalDate data, LocalTime inicio, LocalTime fim) {

        if (data == null || inicio == null || fim == null) {
            return false;
        }

        for (HoraAtendimento h : hora) {

            if (h.getData().equals(data) &&
                h.getHoraInicio().equals(inicio) &&
                h.getHoraFim().equals(fim)) {

                return h.liberarHorario();
            }
        }

        return false;
    }
}
